async function initializeViewer() {
    agoraClient = AgoraRTC.createClient({
        mode: "live",
        codec: "vp8"
    });

    await agoraClient.setClientRole("audience");

    agoraClient.on("user-published", async (user, mediaType) => {
        await agoraClient.subscribe(user, mediaType);

        if (mediaType === 'video') {
            const videoElement = document.getElementById("videoPreview");
            user.videoTrack.play("videoPreview");
            // Ensure the video is horizontally flipped
            videoElement.style.transform = 'scaleX(-1)';

            handleResume();
        }

        if (mediaType === 'audio') {
            user.audioTrack.play();
        }
    });

    agoraClient.on("user-unpublished", (user, mediaType) => {
        if (mediaType === 'video') {
            handlePause();
        }
    });

    console.log("Agora client initialized");
    await agoraClient.join(
        agoraConfig.appId,
        agoraConfig.channel,
        agoraConfig.token,
        agoraConfig.uid
    );
}

document.addEventListener('DOMContentLoaded', function() {
    if (typeof AgoraRTC !== 'undefined') {
        initializeViewer().catch(console.error);
    }
});
