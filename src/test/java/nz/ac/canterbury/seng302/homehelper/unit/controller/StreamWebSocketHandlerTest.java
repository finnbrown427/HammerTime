package nz.ac.canterbury.seng302.homehelper.unit.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import nz.ac.canterbury.seng302.homehelper.websocket.StreamWebSocketHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


/** * Tests for the StreamWebSocketHandler class.
 * These tests cover starting streams, joining streams, and handling WebSocket events.
 * ChatGPT helped significantly with mocking the WebSocketSession behavior
 */
class StreamWebSocketHandlerTest {

    private final ObjectMapper om = new ObjectMapper();
    private StreamWebSocketHandler handler;

    private static StreamService streamServiceSpy;


    @BeforeEach
    void setUp() {
        handler = new StreamWebSocketHandler();
    }

    private WebSocketSession mockSession(String id, boolean open) {
        WebSocketSession s = mock(WebSocketSession.class);
        when(s.getId()).thenReturn(id);
        when(s.isOpen()).thenReturn(open);
        return s;
    }

    private static List<TextMessage> capturedMessages(WebSocketSession s) throws Exception {
        ArgumentCaptor<TextMessage> cap = ArgumentCaptor.forClass(TextMessage.class);
        verify(s, atLeast(0)).sendMessage(cap.capture());
        return cap.getAllValues();
    }

    private JsonNode asJson(TextMessage msg) throws Exception {
        return om.readTree(msg.getPayload());
    }

    private void send(WebSocketSession s, String json) {
        handler.handleTextMessage(s, new TextMessage(json));
    }

    @Test
    void startStream_sendsConfirmationToStreamer() throws Exception {
        WebSocketSession streamer = mockSession("streamer-1", true);

        send(streamer, """
            {"type":"start-stream","streamId":"s1"}
        """);

        List<TextMessage> msgs = capturedMessages(streamer);
        assertEquals(1, msgs.size());
        JsonNode j = asJson(msgs.get(0));
        assertEquals("stream-started", j.get("type").asText());
        assertEquals("s1", j.get("streamId").asText());
        assertEquals(0, j.get("viewerCount").asInt());
    }

    @Test
    void joinExistingStream_notifiesViewerAndUpdatesCounts() throws Exception {
        WebSocketSession streamer = mockSession("streamer-1", true);
        WebSocketSession viewer = mockSession("viewer-1", true);

        send(streamer, """
            {"type":"start-stream","streamId":"s2"}
        """);

        send(viewer, """
            {"type":"join-stream","streamId":"s2"}
        """);

        // Viewer should get "stream-joined" then a "viewer-count"
        List<TextMessage> viewerMsgs = capturedMessages(viewer);
        assertTrue(viewerMsgs.size() >= 2);
        JsonNode joined = asJson(viewerMsgs.get(0));
        assertEquals("stream-joined", joined.get("type").asText());
        assertEquals("s2", joined.get("streamId").asText());
        assertEquals(1, joined.get("viewerCount").asInt());

        boolean hasViewerCountToViewer = viewerMsgs.stream()
                .map(m -> {
                    try { return asJson(m); } catch (Exception e) { throw new RuntimeException(e); }
                })
                .anyMatch(j -> "viewer-count".equals(j.get("type").asText())
                        && j.get("count").asInt() == 1
                        && "s2".equals(j.get("streamId").asText()));
        assertTrue(hasViewerCountToViewer, "viewer should receive viewer-count=1");

        List<TextMessage> streamerMsgs = capturedMessages(streamer);
        boolean hasViewerCountToStreamer = streamerMsgs.stream()
                .map(m -> {
                    try { return asJson(m); } catch (Exception e) { throw new RuntimeException(e); }
                })
                .anyMatch(j -> "viewer-count".equals(j.get("type").asText())
                        && j.get("count").asInt() == 1
                        && "s2".equals(j.get("streamId").asText()));
        assertTrue(hasViewerCountToStreamer, "streamer should receive viewer-count=1");
    }

    @Test
    void joinMissingStream_sendsNotFound() throws Exception {
        WebSocketSession viewer = mockSession("viewer-x", true);

        send(viewer, """
            {"type":"join-stream","streamId":"nope"}
        """);

        List<TextMessage> msgs = capturedMessages(viewer);
        assertEquals(1, msgs.size());
        JsonNode j = asJson(msgs.get(0));
        assertEquals("stream-not-found", j.get("type").asText());
        assertEquals("nope", j.get("streamId").asText());
    }

    @Test
    void endStream_notifiesViewers_andCleansUp() throws Exception {
        WebSocketSession streamer = mockSession("str-3", true);
        WebSocketSession v1 = mockSession("v1", true);
        WebSocketSession v2 = mockSession("v2", true);

        send(streamer, """
            {"type":"start-stream","streamId":"s3"}
        """);
        send(v1, """
            {"type":"join-stream","streamId":"s3"}
        """);
        send(v2, """
            {"type":"join-stream","streamId":"s3"}
        """);

        send(streamer, """
            {"type":"end-stream","streamId":"s3"}
        """);

        for (WebSocketSession v : new WebSocketSession[]{v1, v2}) {
            List<TextMessage> msgs = capturedMessages(v);
            boolean gotEnded = msgs.stream().anyMatch(m -> {
                try {
                    JsonNode j = asJson(m);
                    return "stream-ended".equals(j.get("type").asText())
                            && "s3".equals(j.get("streamId").asText());
                } catch (Exception e) { return false; }
            });
            assertTrue(gotEnded, "viewer should receive stream-ended");
        }

        WebSocketSession v3 = mockSession("v3", true);
        send(v3, """
            {"type":"join-stream","streamId":"s3"}
        """);
        List<TextMessage> v3Msgs = capturedMessages(v3);
        JsonNode j = asJson(v3Msgs.get(0));
        assertEquals("stream-not-found", j.get("type").asText());
    }

    @Test
    void joinMockStream_initializesAndBroadcastsCount() throws Exception {
        WebSocketSession viewer = mockSession("vm1", true);

        send(viewer, """
            {"type":"join-mock-stream","streamId":"mock1"}
        """);

        List<TextMessage> msgs = capturedMessages(viewer);
        assertTrue(msgs.size() >= 2, "viewer should get stream-joined and viewer-count");
        JsonNode first = asJson(msgs.get(0));
        assertEquals("stream-joined", first.get("type").asText());
        assertEquals("mock1", first.get("streamId").asText());
        assertEquals(1, first.get("viewerCount").asInt());

        boolean hasViewerCount = msgs.stream().anyMatch(m -> {
            try {
                JsonNode j = asJson(m);
                return "viewer-count".equals(j.get("type").asText())
                        && j.get("count").asInt() == 1
                        && "mock1".equals(j.get("streamId").asText());
            } catch (Exception e) { return false; }
        });
        assertTrue(hasViewerCount, "viewer should receive viewer-count=1");
    }

    @Test
    void afterConnectionClosed_viewer_updatesCountsAndRemovesMapping() throws Exception {
        WebSocketSession streamer = mockSession("str-4", true);
        WebSocketSession viewer = mockSession("vv-4", true);

        send(streamer, """
            {"type":"start-stream","streamId":"s4"}
        """);
        send(viewer, """
            {"type":"join-stream","streamId":"s4"}
        """);

        clearInvocations(streamer, viewer);

        handler.afterConnectionClosed(viewer, CloseStatus.NORMAL);

        ArgumentCaptor<TextMessage> streamerCap = ArgumentCaptor.forClass(TextMessage.class);
        verify(streamer, atLeast(1)).sendMessage(streamerCap.capture());
        boolean hasZero = streamerCap.getAllValues().stream().anyMatch(m -> {
            try {
                JsonNode j = asJson(m);
                return "viewer-count".equals(j.get("type").asText())
                        && j.get("count").asInt() == 0
                        && "s4".equals(j.get("streamId").asText());
            } catch (Exception e) { return false; }
        });
        assertTrue(hasZero, "streamer should be notified count=0");
    }

    @Test
    void afterConnectionClosed_streamer_triggersEndAndCleanup() throws Exception {
        WebSocketSession streamer = mockSession("str-5", true);
        WebSocketSession viewer = mockSession("vv-5", true);

        send(streamer, """
            {"type":"start-stream","streamId":"s5"}
        """);
        send(viewer, """
            {"type":"join-stream","streamId":"s5"}
        """);

        clearInvocations(viewer);

        handler.afterConnectionClosed(streamer, CloseStatus.NORMAL);

        // Viewers should NOT receive stream-ended (stream persists)
        verify(viewer, never()).sendMessage(argThat(m -> {
            try {
                JsonNode j = asJson((TextMessage) m);
                return "stream-ended".equals(j.get("type").asText());
            } catch (Exception e) { return false; }
        }));

        // New viewer can still join
        WebSocketSession anotherViewer = mockSession("vv-6", true);
        send(anotherViewer, """
        {"type":"join-stream","streamId":"s5"}
    """);
        ArgumentCaptor<TextMessage> anotherCap = ArgumentCaptor.forClass(TextMessage.class);
        verify(anotherViewer, atLeastOnce()).sendMessage(anotherCap.capture());
    }

    @Test
    void updateStreamerWithPauseWarningBanner_sendsWarningMessage() throws Exception {
        WebSocketSession streamer = mockSession("streamer-pause", true);
        String streamId = "100";

        // Manually add the streamer to the handler's map
        handler.handleTextMessage(streamer, new TextMessage(String.format("""
        {"type":"start-stream","streamId":"%s"}
    """, streamId)));

        // Clear previous messages
        clearInvocations(streamer);

        // Call the method directly
        handler.updateStreamerWithPauseWarningBanner(Long.parseLong(streamId));

        List<TextMessage> msgs = capturedMessages(streamer);
        assertEquals(1, msgs.size());

        JsonNode j = asJson(msgs.get(0));
        assertEquals("stream-pause-warning", j.get("type").asText());
        assertEquals("100", j.get("streamId").asText());
    }

    @Test
    void handleStreamPaused_streamIsPaused_viewersGetPauseMessage() throws Exception {
        WebSocketSession streamer = mockSession("streamer-id", true);
        WebSocketSession viewer = mockSession("viewer1-id", true);

        send(streamer, "{\"type\":\"start-stream\",\"streamId\":\"stream1\"}");
        send(viewer, "{\"type\":\"join-stream\",\"streamId\":\"stream1\"}");

        clearInvocations(viewer);

        send(streamer, "{\"type\":\"stream-paused\",\"streamId\":\"stream1\"}");

        List<TextMessage> messages = capturedMessages(viewer);
        assertTrue(messages.size() >= 1, "Viewer should receive pause notification");

        boolean receivedPauseMessage = messages.stream().anyMatch(msg -> {
            try {
                JsonNode json = asJson(msg);
                return "stream-paused".equals(json.get("type").asText())
                        && "stream1".equals(json.get("streamId").asText());
            } catch (Exception e) {
                return false;
            }
        });

        assertTrue(receivedPauseMessage, "Viewer should receive stream-paused message");
    }

    @Test
    void handleStreamResumed_streamIsResumed_viewersGetResumeMessage() throws Exception {
        WebSocketSession streamer = mockSession("streamer-id", true);
        WebSocketSession viewer = mockSession("viewer1-id", true);

        send(streamer, "{\"type\":\"start-stream\",\"streamId\":\"stream1\"}");
        send(viewer, "{\"type\":\"join-stream\",\"streamId\":\"stream1\"}");

        clearInvocations(viewer);

        send(streamer, "{\"type\":\"stream-resumed\",\"streamId\":\"stream1\"}");

        List<TextMessage> messages = capturedMessages(viewer);
        assertTrue(messages.size() >= 1, "Viewer should receive resume notification");

        boolean receivedResumeMessage = messages.stream().anyMatch(msg -> {
            try {
                JsonNode json = asJson(msg);
                return "stream-resumed".equals(json.get("type").asText())
                        && "stream1".equals(json.get("streamId").asText());
            } catch (Exception e) {
                return false;
            }
        });

        assertTrue(receivedResumeMessage, "Viewer should receive stream-resumed message");
    }

    @Test
    void updateStreamerWithStreamEnd_sendsEndMessage() throws Exception {
        WebSocketSession streamer = mockSession("streamer-end", true);
        String streamId = "200";

        handler.handleTextMessage(streamer, new TextMessage(String.format("""
        {"type":"start-stream","streamId":"%s"}
    """, streamId)));

        clearInvocations(streamer);

        handler.updateStreamerWithStreamEnd(Long.parseLong(streamId));

        List<TextMessage> msgs = capturedMessages(streamer);
        assertEquals(1, msgs.size());

        JsonNode j = asJson(msgs.get(0));
        assertEquals("stream-pause-end", j.get("type").asText());
        assertEquals(streamId, j.get("streamId").asText());
    }

    @Test
    void testEndStreamExternally_triggersEndAndCleanup() throws Exception {
        String streamId = "1";
        WebSocketSession streamer = mockSession("str-ext", true);
        WebSocketSession v1 = mockSession("v1-ext", true);
        WebSocketSession v2 = mockSession("v2-ext", true);

        send(streamer, String.format("{\"type\":\"start-stream\",\"streamId\":\"%s\"}", streamId));
        send(v1, String.format("{\"type\":\"join-stream\",\"streamId\":\"%s\"}", streamId));
        send(v2, String.format("{\"type\":\"join-stream\",\"streamId\":\"%s\"}", streamId));

        clearInvocations(v1, v2);

        handler.handleEndStream(Long.parseLong(streamId));

        for (WebSocketSession v : new WebSocketSession[]{v1, v2}) {
            List<TextMessage> msgs = capturedMessages(v);
            boolean gotEnded = msgs.stream().anyMatch(m -> {
                try {
                    JsonNode j = asJson(m);
                    return "stream-ended".equals(j.get("type").asText())
                            && streamId.equals(j.get("streamId").asText());
                } catch (Exception e) { return false; }
            });
            assertTrue(gotEnded, "viewer should receive stream-ended");
        }

        // After cleanup, joining again should send stream-not-found
        WebSocketSession v3 = mockSession("v3-ext", true);
        send(v3, String.format("{\"type\":\"join-stream\",\"streamId\":\"%s\"}", streamId));
        List<TextMessage> v3Msgs = capturedMessages(v3);
        JsonNode j = asJson(v3Msgs.get(0));
        assertEquals("stream-not-found", j.get("type").asText());
        assertEquals(streamId, j.get("streamId").asText());
    }

    @Test
    void testUpdateViewersAndStreamerWithNewDonation_sendsDonationMessage() throws Exception {
        WebSocketSession streamer = mockSession("streamer-donate", true);
        WebSocketSession viewer = mockSession("viewer-donate", true);
        String streamId = "300";

        Account donor = mock(Account.class);
        when(donor.getProfilePicture()).thenReturn("profile-pic-url");
        when(donor.getUsername()).thenReturn("donor user");

        send(streamer, String.format("{\"type\":\"start-stream\",\"streamId\":\"%s\"}", streamId));
        send(viewer, String.format("{\"type\":\"join-stream\",\"streamId\":\"%s\"}", streamId));

        clearInvocations(streamer, viewer);

        handler.updateViewersAndStreamerWithNewDonation(Long.parseLong(streamId), 50L, "Great stream!", donor);

        for (WebSocketSession s : new WebSocketSession[]{streamer, viewer}) {
            List<TextMessage> msgs = capturedMessages(s);

            boolean gotDonation = msgs.stream().allMatch(m -> {
                try {
                    JsonNode j = asJson(m);
                    return "new-donation".equals(j.get("type").asText())
                            && 50 == j.get("amount").asInt()
                            && "Great stream!".equals(j.get("message").asText())
                            && "donor user".equals(j.get("donorUsername").asText())
                            && "profile-pic-url".equals(j.get("donorProfilePic").asText());
                } catch (Exception e) { return false; }
            });
            assertTrue(gotDonation, "Both streamer and viewer should receive new-donation message");
        }
    }

    @Test
    void testSendChatMessage_broadcastsToBothStreamerAndViewers() throws Exception {
        String streamId = "300";

        WebSocketSession streamer = mockSession("str-chat", true);
        WebSocketSession v1 = mockSession("v1-chat", true);
        WebSocketSession v2 = mockSession("v2-chat", true);

        send(streamer, String.format("{\"type\":\"start-stream\",\"streamId\":\"%s\"}", streamId));
        send(v1, String.format("{\"type\":\"join-stream\",\"streamId\":\"%s\"}", streamId));
        send(v2, String.format("{\"type\":\"join-stream\",\"streamId\":\"%s\"}", streamId));

        clearInvocations(streamer, v1, v2);

        Account sender = mock(Account.class);
        when(sender.getUsername()).thenReturn("chatter");
        when(sender.getProfilePicture()).thenReturn("pic-url");

        ChatMessage msg = new ChatMessage();
        msg.setSender(sender);
        msg.setContent("hello everyone!");
        LocalDateTime now = LocalDateTime.now();
        msg.setCreatedAt(now);

        handler.sendChatMessage(Long.parseLong(streamId), msg);

        for (WebSocketSession s : new WebSocketSession[]{streamer, v1, v2}) {
            List<TextMessage> sent = capturedMessages(s);
            assertEquals(1, sent.size()); // Everyone gets 1 chat message (including streamer)

            JsonNode j = asJson(sent.get(0));
            assertEquals("chat-message", j.get("type").asText());
            assertEquals(streamId, j.get("streamId").asText());
            assertEquals("chatter", j.get("username").asText());
            assertEquals("hello everyone!", j.get("text").asText());
            assertEquals("pic-url", j.get("profilePicture").asText());
            assertEquals(now.toString(), j.get("timestamp").asText());
        }
    }
}
