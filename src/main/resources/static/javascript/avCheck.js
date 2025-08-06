let localStream = null;
let audioContext = null;
let mediaRecorder = null;
let audioChunks = [];
let mediaPermissionDenied = true;

// ChatGPT helped develop the JavaScript code for audio/video check and recording functionality
async function initializeMediaDevices() {
    try {
        // Disable button start stream button until permissions are granted
        const startStreamBtn = document.getElementById('proceedToStream');
        startStreamBtn.disabled = true;

        localStream = await navigator.mediaDevices.getUserMedia({
            video: true,
            audio: true
        });

        // Display video preview
        const videoPreview = document.getElementById('videoPreview');
        videoPreview.srcObject = localStream;
        videoPreview.style.transform = 'scaleX(-1)'; // Mirror effect

        // Initialize audio context for testing
        audioContext = new (window.AudioContext || window.webkitAudioContext)();
        const source = audioContext.createMediaStreamSource(localStream);
        const analyser = audioContext.createAnalyser();
        source.connect(analyser);

        // Enable recording button once everything is set up
        document.getElementById('startRecording').disabled = false;

        startStreamBtn.disabled = false;

        mediaPermissionDenied = false;
    } catch (error) {
        console.error('Error accessing media devices:', error);
        document.getElementById('proceedToStream').disabled = true;

        const errorElement = document.getElementById('errorMessage');
        errorElement.textContent = 'Camera or microphone access was denied. Please refresh, enable permissions and try again.';
        errorElement.style.display = 'block';

        mediaPermissionDenied = true;
    }
}

// Handle recording functionality
function startRecording() {
    if (!localStream) return;

    const audioStream = new MediaStream(localStream.getAudioTracks());
    audioChunks = [];
    mediaRecorder = new MediaRecorder(audioStream, { mimeType: 'audio/webm' });

    mediaRecorder.ondataavailable = (event) => {
        audioChunks.push(event.data);
    };

    mediaRecorder.onstop = () => {
        const audioBlob = new Blob(audioChunks, { type: 'audio/webm' });
        const audioUrl = URL.createObjectURL(audioBlob);
        const audio = document.getElementById('audioPlayback');
        audio.src = audioUrl;
        document.getElementById('audioPlaybackContainer').style.display = 'block';
    };

    mediaRecorder.start();
    document.getElementById('startRecording').disabled = true;
    document.getElementById('stopRecording').disabled = false;
}

function stopRecording() {
    if (mediaRecorder && mediaRecorder.state !== 'inactive') {
        mediaRecorder.stop();
        document.getElementById('startRecording').disabled = false;
        document.getElementById('stopRecording').disabled = true;
    }
}

function proceedToStream() {
    if (localStream) {
        localStream.getTracks().forEach(track => track.stop());
    }
    const contextPath = /*[[${#httpServletRequest.contextPath}]]*/
    window.location.href = contextPath + '/stream';
}

// Initialize when page loads
document.addEventListener('DOMContentLoaded', () => {
    initializeMediaDevices();

    // Add event listeners to buttons
    document.getElementById('startRecording').addEventListener('click', startRecording);
    document.getElementById('stopRecording').addEventListener('click', stopRecording);

    const startStreamBtn = document.getElementById('proceedToStream');
    if (startStreamBtn) {
        startStreamBtn.addEventListener('click', function(event) {
            if (mediaPermissionDenied) {
                startStreamBtn.removeEventListener('click', proceedToStream);
                event.preventDefault();
            } else {
                proceedToStream();
                event.preventDefault();
            }
        });
    }
});

// Only export the function if being used by Jest.
if (typeof module !== 'undefined') {
    module.exports = { initializeMediaDevices, startRecording, stopRecording, proceedToStream };
}