package nz.ac.canterbury.seng302.homehelper.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.ChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket handler for managing streaming sessions.
 * This class handles WebSocket connections for streamers and viewers,
 * allowing them to start streams, join streams, and receive updates on viewer counts.
 */
@Component
public class StreamWebSocketHandler extends TextWebSocketHandler implements StreamNotifier {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, WebSocketSession> streamers = new ConcurrentHashMap<>();
    private final Map<String, Set<WebSocketSession>> streamViewers = new ConcurrentHashMap<>();
    private final Map<String, String> viewerToStream = new ConcurrentHashMap<>();
    private final Set<String> mockStreams = ConcurrentHashMap.newKeySet();
    private final Map<String, Boolean> streamPauseStates = new ConcurrentHashMap<>();

    Logger logger = LoggerFactory.getLogger(StreamWebSocketHandler.class);

    /**
     * This method is called when a new WebSocket connection is established.
     * It can be used to initialize resources or send a welcome message.
     * @param session The WebSocket session that was opened.
     * @param message The message sent by the client.
     */
    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            JsonNode jsonNode = objectMapper.readTree(message.getPayload());
            String type = jsonNode.get("type").asText();

            switch (type) {
                case "start-stream":
                    handleStartStream(session, jsonNode);
                    break;
                case "join-stream":
                    handleJoinStream(session, jsonNode);
                    break;
                case "end-stream":
                    handleEndStream(session, jsonNode);
                    break;
                case "join-mock-stream":
                    handleJoinMockStream(session, jsonNode);
                    break;
                case "stream-paused":
                    handleStreamPaused(session, jsonNode);
                    break;
                case "stream-resumed":
                    handleStreamResumed(session, jsonNode);
                    break;
                default:
                    logger.info("Unknown message type: {}", type);
            }
        } catch (Exception e) {
            logger.error("Error handling WebSocket message: {}", e.getMessage());
        }
    }

    /**
     * Handles the start of a stream by adding the streamer to the map and initializing the viewer set.
     * It sends a confirmation message back to the streamer.
     * @param session The WebSocket session of the streamer.
     * @param jsonNode The JSON node containing the streamId.
     * @throws IOException If an error occurs while sending messages.
     */
    private void handleStartStream(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        // Check if another streamer is already active for this stream
        WebSocketSession existingStreamer = streamers.get(streamId);
        if (existingStreamer != null && existingStreamer.isOpen()) {
            // Another streamer is already active, send conflict message
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                "type", "stream-already-active",
                "streamId", streamId
            ))));
            logger.info("Stream already active, rejecting new streamer: {}", streamId);
            return;
        }

        // Close any existing connection for this stream (cleanup)
        if (existingStreamer != null) {
            try {
                existingStreamer.close();
            } catch (IOException e) {
                logger.info("Error closing existing streamer connection: {}", e.getMessage());
            }
        }

        // Preserve existing viewers when streamer reconnects
        Set<WebSocketSession> existingViewers = streamViewers.get(streamId);
        if (existingViewers == null) {
            existingViewers = ConcurrentHashMap.newKeySet();
        }

        streamers.put(streamId, session);
        streamViewers.put(streamId, existingViewers);
        streamPauseStates.put(streamId, false); // Initialize pause state

        // Send confirmation to streamer with current viewer count
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                "type", "stream-started",
                "streamId", streamId,
                "viewerCount", existingViewers.size()
        ))));

        // Update viewer count for all existing viewers to notify them that streamer is back
        if (!existingViewers.isEmpty()) {
            updateViewerCount(streamId);
        }

        logger.info("Stream started: {} with {} existing viewers", streamId, existingViewers.size());
    }

    /**
     * Handles a viewer joining a stream.
     * If the stream exists and has an active streamer, the viewer is added to the stream.
     * If the stream does not exist, an error message is sent to the viewer.
     * @param session The WebSocket session of the viewer.
     * @param jsonNode The JSON node containing the streamId.
     * @throws IOException If an error occurs while sending messages.
     */
    private void handleJoinStream(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        Set<WebSocketSession> viewers = streamViewers.get(streamId);
        WebSocketSession streamer = streamers.get(streamId);

        if (viewers != null) {
            // Add viewer to stream (even if streamer is away)
            viewers.add(session);
            viewerToStream.put(session.getId(), streamId);

            // Get pause state - simplified to avoid circular dependency
            boolean isPaused = streamPauseStates.getOrDefault(streamId, false);

            // Send confirmation to viewer
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                    "type", "stream-joined",
                    "streamId", streamId,
                    "viewerCount", viewers.size(),
                    "isPaused", isPaused
            ))));

            // Update viewer count for all viewers
            if (streamer != null && streamer.isOpen()) {
                // Streamer is active, update for streamer and all viewers
                updateViewerCount(streamId);
            } else {
                // Streamer is away, just update for all viewers
                updateViewerCountForAllViewers(streamId);
            }

            logger.info("Viewer joined stream: {} (Total: {})", streamId, viewers.size());
        } else {
            // Stream not found
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                    "type", "stream-not-found",
                    "streamId", streamId
            ))));
        }
    }

    /**
     * Handles joining a mock stream, which is a stream without an actual streamer.
     * This allows viewers to join and interact with mock streams.
     * @param session The WebSocket session of the viewer.
     * @param jsonNode The JSON node containing the streamId.
     * @throws IOException If an error occurs while sending messages.
     */
    private void handleJoinMockStream(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        // Initialize mock stream if it doesn't exist
        if (!streamViewers.containsKey(streamId)) {
            streamViewers.put(streamId, ConcurrentHashMap.newKeySet());
            mockStreams.add(streamId);
            logger.info("Mock stream initialized: {}", streamId);
        }

        Set<WebSocketSession> viewers = streamViewers.get(streamId);

        // Add viewer to mock stream
        viewers.add(session);
        viewerToStream.put(session.getId(), streamId);

        // Send confirmation to viewer
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                "type", "stream-joined",
                "streamId", streamId,
                "viewerCount", viewers.size()
        ))));

        // Update viewer count for all viewers (no streamer to notify)
        updateMockStreamViewerCount(streamId);

        logger.info("Viewer joined mock stream: {} (Total: {})", streamId, viewers.size());
    }

    /**
     * Handles the end of a stream, notifying all viewers and cleaning up resources.
     * @param session The WebSocket session of the streamer.
     * @param jsonNode The JSON node containing the streamId.
     * @throws IOException If an error occurs while sending messages.
     */
    private void handleEndStream(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        Set<WebSocketSession> viewers = streamViewers.get(streamId);

        if (viewers != null) {
            // Notify all viewers that stream has ended
            viewers.forEach(viewer -> {
                try {
                    if (viewer.isOpen()) {
                        viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                "type", "stream-ended",
                                "streamId", streamId
                        ))));
                    }
                    viewerToStream.remove(viewer.getId());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // finish off cleanup
            streamers.remove(streamId);
            streamViewers.remove(streamId);
            streamPauseStates.remove(streamId);

            logger.info("Stream ended: {}", streamId);
        }
    }

    /**
     * Handles the end of a stream, notifying all viewers and cleaning up resources.
     * This method is called externally when a stream ends.
     * @param streamId The ID of the stream that has ended.
     */
    @Override
    public void handleEndStream(Long streamId) {
        Set<WebSocketSession> viewers = streamViewers.get(streamId.toString());

        if (viewers != null) {
            // Notify all viewers that stream has ended
            viewers.forEach(viewer -> {
                try {
                    if (viewer.isOpen()) {
                        viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                "type", "stream-ended",
                                "streamId", streamId
                        ))));
                    }
                    viewerToStream.remove(viewer.getId());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // finish off cleanup
            streamers.remove(streamId.toString());
            streamViewers.remove(streamId.toString());
            streamPauseStates.remove(streamId.toString());

            logger.info("Stream ended: {}", streamId);
        }
    }



    /**
     * Handles when a streamer pauses their stream.
     * @param session The WebSocket session of the streamer.
     * @param jsonNode The JSON node containing the streamId.
     * @throws IOException If an error occurs while sending messages.
     */
    private void handleStreamPaused(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        if (streamers.get(streamId) == session) {
            // Track pause state locally
            streamPauseStates.put(streamId, true);
            
            Set<WebSocketSession> viewers = streamViewers.get(streamId);

            if (viewers != null) {
                for (WebSocketSession viewer : viewers) {
                    if (viewer.isOpen()) {
                        viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                "type", "stream-paused",
                                "streamId", streamId
                        ))));
                    }
                }
            }
            logger.info("Stream paused: {}", streamId);
        }
    }

    /**
     * Handles when a streamer resumes their stream.
     * @param session The WebSocket session of the streamer.
     * @param jsonNode The JSON node containing the streamId.
     * @throws IOException If an error occurs while sending messages.
     */
    private void handleStreamResumed(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        if (streamers.get(streamId) == session) {
            // Track pause state locally
            streamPauseStates.put(streamId, false);
            
            Set<WebSocketSession> viewers = streamViewers.get(streamId);

            if (viewers != null) {
                for (WebSocketSession viewer : viewers) {
                    if (viewer.isOpen()) {
                        viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                "type", "stream-resumed",
                                "streamId", streamId
                        ))));
                    }
                }
            }
            logger.info("Stream resumed: {}", streamId);
        }
    }

    /**
     * This method is called when a WebSocket connection is closed.
     * It checks if the session was a streamer or a viewer and handles cleanup accordingly.
     * @param session The WebSocket session that was closed.
     * @param status The close status.
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String sessionId = session.getId();

        // Check if this was a streamer
        streamers.entrySet().removeIf(entry -> {
            if (entry.getValue() == session) {
                String streamId = entry.getKey();
                logger.info("Streamer disconnected temporarily: {}, preserving viewers", streamId);
                return true;
            }
            return false;
        });

        // Check if this was a viewer + what type of viewer
        String streamId = viewerToStream.get(sessionId);
        if (streamId != null) {
            Set<WebSocketSession> viewers = streamViewers.get(streamId);
            if (viewers != null) {
                viewers.remove(session);
                
                // Update viewer count for all viewers (and streamer if active)
                updateViewerCount(streamId);

                logger.info("Viewer left stream: {} (Remaining: {})", streamId, viewers.size());
            }
            viewerToStream.remove(sessionId);
        }
    }

    /**
     * Updates the viewer count for a stream and notifies the streamer and all viewers.
     * This is used when a viewer joins or leaves a stream.
     * @param streamId The ID of the stream.
     */
    private void updateViewerCount(String streamId) {
        WebSocketSession streamer = streamers.get(streamId);
        Set<WebSocketSession> viewers = streamViewers.get(streamId);

        if (streamer != null && streamer.isOpen() && viewers != null) {
            try {
                streamer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                        "type", "viewer-count",
                        "count", viewers.size(),
                        "streamId", streamId
                ))));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Always update viewer count for all viewers, regardless of streamer status
        updateViewerCountForAllViewers(streamId);
    }

    /**
     * Updates the viewer count for all viewers of a stream, regardless of streamer status.
     * This ensures viewers get updated counts even when the streamer is temporarily away.
     * @param streamId The ID of the stream.
     */
    private void updateViewerCountForAllViewers(String streamId) {
        Set<WebSocketSession> viewers = streamViewers.get(streamId);

        if (viewers != null) {
            try {
                for (WebSocketSession viewer : viewers) {
                    if (viewer.isOpen()) {
                        viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                "type", "viewer-count",
                                "count", viewers.size(),
                                "streamId", streamId
                        ))));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Updates the viewer count for mock streams and notifies all viewers.
     * This is used when a mock stream is joined or when viewers leave.
     * @param streamId The ID of the mock stream.
     */
    private void updateMockStreamViewerCount(String streamId) {
        Set<WebSocketSession> viewers = streamViewers.get(streamId);

        if (viewers != null) {
            try {
                for (WebSocketSession viewer : viewers) {
                    if (viewer.isOpen()) {
                        viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                "type", "viewer-count",
                                "count", viewers.size(),
                                "streamId", streamId
                        ))));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * this sends a message to the owner of the stream (if exists)
     * this tells them to display the warning banner
     * @param streamId id of stream to notify
     */
    @Override
    public void updateStreamerWithPauseWarningBanner(Long streamId) {
        WebSocketSession streamer = streamers.get(streamId.toString());
        if (streamer != null && streamer.isOpen()) {
            try {
                streamer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                        "type", "stream-pause-warning",
                        "streamId", streamId
                ))));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * this sends a message to the owner of the stream (if exists)
     * this tells them to end stream
     * @param streamId id of stream to notify
     */
    @Override
    public void updateStreamerWithStreamEnd (Long streamId) {
        WebSocketSession streamer = streamers.get(streamId.toString());
        if (streamer != null && streamer.isOpen()) {
            try {
                streamer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                        "type", "stream-pause-end",
                        "streamId", streamId
                ))));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Sends a chat message to all viewers and the streamer of a specific stream.
     * If the stream does not exist, a warning is logged.
     * @param streamId The ID of the stream where the message is sent.
     * @param message The chat message to be sent.
     */
    @Override
    public void sendChatMessage(Long streamId, ChatMessage message) {
        String messageText = message.getContent();
        String username = message.getSender().getUsername();
        String profilePicture = message.getSender().getProfilePicture();
        String timestamp = message.getCreatedAt().toString();

        Set<WebSocketSession> viewers = streamViewers.get(streamId.toString());
        WebSocketSession streamer = streamers.get(streamId.toString());

        if (viewers != null || streamer != null) {
            try {
                if (viewers != null) {
                    for (WebSocketSession viewer : viewers) {
                        if (viewer.isOpen()) {
                            viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                    "type", "chat-message",
                                    "streamId", streamId,
                                    "username", username,
                                    "text", messageText,
                                    "timestamp", timestamp,
                                    "profilePicture", profilePicture
                            ))));
                        }
                    }
                }

                if (streamer != null && streamer.isOpen()) {
                    streamer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                            "type", "chat-message",
                            "streamId", streamId,
                            "username", username,
                            "text", messageText,
                            "timestamp", timestamp,
                            "profilePicture", profilePicture
                    ))));
                }
            } catch (IOException e) {
                logger.error("Error sending chat message in stream {}: {}", streamId, e.getMessage());
            }

            logger.info("Chat message sent in stream {}: {} - {}", streamId, username, message);
        } else {
            logger.warn("Attempted to send chat message to null stream: {}", streamId);
        }
    }

    /**
     * Notifies all viewers of a stream about a new donation.
     * @param streamId The ID of the stream.
     * @param amount The amount donated.
     * @param message The message from the donor.
     * @param donor The Account of the donor.
     */
    @Override
    public void updateViewersAndStreamerWithNewDonation(Long streamId, Long amount, String message, Account donor) {
        Set<WebSocketSession> viewers = streamViewers.get(streamId.toString());
        WebSocketSession streamer = streamers.get(streamId.toString());

        try {
            if (viewers != null) {
                for (WebSocketSession viewer : viewers) {
                    if (viewer.isOpen()) {
                        viewer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                                "type", "new-donation",
                                "amount", amount,
                                "message", message,
                                "donorUsername", donor.getUsername(),
                                "donorProfilePic", donor.getProfilePicture()
                        ))));
                    }
                }
            }

            if (streamer != null && streamer.isOpen()) {
                streamer.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                        "type", "new-donation",
                        "amount", amount,
                        "message", message,
                        "donorUsername", donor.getUsername(),
                        "donorProfilePic", donor.getProfilePicture()
                ))));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
