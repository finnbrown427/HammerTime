package nz.ac.canterbury.seng302.homehelper.websocket;

import nz.ac.canterbury.seng302.homehelper.entity.ChatMessage;

public interface StreamNotifier {
    void updateStreamerWithPauseWarningBanner(Long streamId);
    void updateStreamerWithStreamEnd(Long streamId);
    void handleEndStream(Long streamId);
    void sendChatMessage(Long streamId, ChatMessage message);
}
