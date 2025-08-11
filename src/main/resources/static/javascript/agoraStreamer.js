async function initializeAgora() {
    try {
        agoraClient = AgoraRTC.createClient({
            mode: "live",
            codec: "vp8"
        });

        await agoraClient.setClientRole("host");

        await startStreaming();

    } catch (error) {
        console.error("Error initializing Agora:", error);
        alert("Failed to initialize streaming. Please check your configuration.");
    }
}

async function startStreaming() {
    try {
        await agoraClient.join(
            agoraConfig.appId,
            agoraConfig.channel,
            agoraConfig.token,
            agoraConfig.uid
        );

        [localVideoTrack, localAudioTrack] = await AgoraRTC.createMicrophoneAndCameraTracks();

        localStream = await navigator.mediaDevices.getUserMedia({
            video: true,
            audio: true
        });

        // Display video preview
        const videoPreview = document.getElementById('videoPreview');
        videoPreview.srcObject = localStream;

        await agoraClient.publish([localVideoTrack, localAudioTrack]);

        console.log("Started streaming successfully");
    } catch (error) {
        console.error("Error starting stream:", error);
        alert("Failed to start streaming. Please check your camera and microphone permissions.");
    }
}

async function stopStreaming() {
    try {
        if (localVideoTrack) {
            localVideoTrack.stop();
            localVideoTrack.close();
        }

        if (localAudioTrack) {
            localAudioTrack.stop();
            localAudioTrack.close();
        }

        if (agoraClient) {
            await agoraClient.leave();
        }

        console.log("Stopped streaming successfully");
    } catch (error) {
        console.error("Error stopping stream:", error);
    }
}

document.addEventListener('DOMContentLoaded', function() {
    initializeAgora();
});

window.addEventListener('beforeunload', function() {
    stopStreaming();
});