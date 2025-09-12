package nz.ac.canterbury.seng302.homehelper.websocket;

public interface StreamNotifier {
    void updateStreamerWithPauseWarningBanner(Long streamId);
    void updateStreamerWithStreamEnd(Long streamId);
    void handleEndStream(Long streamId);
}
