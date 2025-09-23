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

        [localAudioTrack, localVideoTrack] = await AgoraRTC.createMicrophoneAndCameraTracks();

        window.localVideoTrack = localVideoTrack;
        window.localAudioTrack = localAudioTrack;

        localVideoTrack.play('videoPreview');

        await agoraClient.publish([localVideoTrack, localAudioTrack]);

        displayInputLossBanner(false);
        updateServerStreamIsErrored(false);

        if (isLivestreamErrored) {
            window.location.reload();
        }

        console.log("Started streaming successfully");
    } catch (error) {
        console.error("Error starting stream:", error);
        alert("Failed to start streaming. Please check your camera and microphone permissions.");
    }
}