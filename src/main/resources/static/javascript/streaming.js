let localStream = null;
let isMuted = false;
let startTime;

async function initializeMediaDevices() {
    try {
        localStream = await navigator.mediaDevices.getUserMedia({
            video: true,
            audio: true
        });

        // Display video preview
        const videoPreview = document.getElementById('videoPreview');
        videoPreview.srcObject = localStream;
        videoPreview.style.transform = 'scaleX(-1)'; // Mirror effect
    } catch (error) {
        console.error('Error accessing media devices:', error);
        alert('Error accessing camera or microphone. Please ensure you have granted the necessary permissions.');
    }
}

function toggleMute() {
    const stream = localStream || global.localStream;
    if (!stream) return;

    const audioTrack = stream.getAudioTracks()[0];
    if (!audioTrack) return;

    audioTrack.enabled = !audioTrack.enabled;
    isMuted = !audioTrack.enabled;
    // Update global mute state
    window.isMuted = isMuted;

    const muteIcon = document.getElementById("mute-icon");
    const basePath = muteIcon.src.substring(0, muteIcon.src.lastIndexOf('/') + 1);

    if (isMuted) {
        muteIcon.src = basePath + 'microphone-muted-icon.svg';
        muteIcon.alt = "Unmute";
    } else {
        muteIcon.src = basePath + 'microphone-icon.svg';
        muteIcon.alt = "Mute";
    }
}

// Reset function for testing
function resetStreamingState() {
    localStream = null;
    isMuted = false;
    window.isMuted = false;
}

function startStreamTimer() {
    // If we have a start time from the database use it, otherwise use the current time
    startTime = (typeof streamStartTime !== 'undefined' && streamStartTime)
        ? streamStartTime
        : Date.now();
    updateStreamTimer();
    setInterval(updateStreamTimer, 1000);
}

function updateStreamTimer() {
    const currentTime = Date.now();
    const elapsedStreamTime = currentTime - startTime;

    const seconds = Math.floor((elapsedStreamTime / 1000) % 60);
    const minutes = Math.floor((elapsedStreamTime / (1000 * 60)) % 60);
    const hours = Math.floor((elapsedStreamTime / (1000 * 60 * 60)));

    let formattedTime;
    if (hours > 99) {
        // Handling for super long streams
        const days = Math.floor(hours / 24);
        const remainingHours = hours % 24;
        formattedTime = `${days}d ${remainingHours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
    } else {
        formattedTime = [
            hours.toString().padStart(2, '0'),
            minutes.toString().padStart(2, '0'),
            seconds.toString().padStart(2, '0')
        ].join(':');
    }
    document.querySelector('.stream-timer').textContent = formattedTime;
}

document.addEventListener('DOMContentLoaded', () => {
    initializeMediaDevices();
    document.getElementById("mute-button").addEventListener("click", toggleMute);

    startStreamTimer();

    // Ensure stream is displayed nicely
    const style = document.createElement('style');
    style.textContent = `
        .main-content-wrapper {
            display: flex;
            justify-content: center;
            padding: 1rem;
            background-color: #f8f9fa;
            min-height: calc(100vh - 50px);
        }
        .main-card {
            width: 80vw;
            max-width: 800px;
            min-width: 320px;
            border: none;
            border-radius: 12px;
        }
        .stream-content {
            width: 100%;
        }
        .livestream_space {
            position: relative;
            background: #000;
            border-radius: 8px;
            overflow: hidden;
        }
        .card {
            border-radius: 6px;
        }
        #videoPreview {
            display: block;
            background: #000;
            object-fit: contain;
        }
        .viewer-count, .sound-bar, .stream-controls {
            position: absolute;
        }
        .viewer-count {
            top: 10px;
            left: 10px;
            background: rgba(0,0,0,0.7);
            color: white;
            border-radius: 4px;
        }
        .stream-controls {
            bottom: 10px;
            right: 10px;
        }
        @media (max-width: 768px) {
            .main-card {
                width: 95vw;
            }
            .main-content-wrapper {
                padding: 0.5rem;
            }
        }
    `;
    document.head.appendChild(style);
});

// Only export the function if being used by Jest
if (typeof module !== 'undefined') {
    module.exports = { initializeMediaDevices, startStreamTimer, updateStreamTimer, toggleMute, resetStreamingState };
}
