package nz.ac.canterbury.seng302.homehelper.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class StreamWebSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Map of streamId -> streamer session
    private final Map<String, WebSocketSession> streamers = new ConcurrentHashMap<>();

    // Map of streamId -> set of viewer sessions
    private final Map<String, Set<WebSocketSession>> streamViewers = new ConcurrentHashMap<>();

    // Map of session -> streamId (to track which stream a viewer is watching)
    private final Map<String, String> viewerToStream = new ConcurrentHashMap<>();

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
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
                default:
                    System.out.println("Unknown message type: " + type);
            }
        } catch (Exception e) {
            System.err.println("Error handling WebSocket message: " + e.getMessage());
        }
    }

    private void handleStartStream(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        streamers.put(streamId, session);
        streamViewers.put(streamId, ConcurrentHashMap.newKeySet());

        // Send confirmation to streamer
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                "type", "stream-started",
                "streamId", streamId,
                "viewerCount", 0
        ))));

        System.out.println("Stream started: " + streamId);
    }

    private void handleJoinStream(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String streamId = jsonNode.get("streamId").asText();

        Set<WebSocketSession> viewers = streamViewers.get(streamId);
        WebSocketSession streamer = streamers.get(streamId);

        if (viewers != null && streamer != null && streamer.isOpen()) {
            // Add viewer to stream
            viewers.add(session);
            viewerToStream.put(session.getId(), streamId);

            // Send confirmation to viewer
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                    "type", "stream-joined",
                    "streamId", streamId,
                    "viewerCount", viewers.size()
            ))));

            // Update viewer count for streamer
            updateViewerCount(streamId);

            System.out.println("Viewer joined stream: " + streamId + " (Total: " + viewers.size() + ")");
        } else {
            // Stream not found
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                    "type", "stream-not-found",
                    "streamId", streamId
            ))));
        }
    }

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

            // Clean up stream
            streamers.remove(streamId);
            streamViewers.remove(streamId);

            System.out.println("Stream ended: " + streamId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String sessionId = session.getId();

        // Check if this was a streamer
        streamers.entrySet().removeIf(entry -> {
            if (entry.getValue() == session) {
                String streamId = entry.getKey();
                try {
                    handleEndStream(session, objectMapper.createObjectNode().put("streamId", streamId));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return true;
            }
            return false;
        });

        // Check if this was a viewer
        String streamId = viewerToStream.get(sessionId);
        if (streamId != null) {
            Set<WebSocketSession> viewers = streamViewers.get(streamId);
            if (viewers != null) {
                viewers.remove(session);
                updateViewerCount(streamId);
                System.out.println("Viewer left stream: " + streamId + " (Remaining: " + viewers.size() + ")");
            }
            viewerToStream.remove(sessionId);
        }
    }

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
}