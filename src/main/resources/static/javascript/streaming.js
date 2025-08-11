let localStream = null;
let isMuted = false;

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

document.addEventListener('DOMContentLoaded', () => {
    initializeMediaDevices();
    document.getElementById("mute-button").addEventListener("click", toggleMute);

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
            background: rgba(255,255,255,0.5);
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


let websocket = null;
let currentStreamId = streamId;


function startStreaming() {
    if (!currentStreamId) {
        console.error('Stream ID not initialized');
        return;
    }
    try {
        connectWebSocket();
        console.log('Attempting to start stream:', currentStreamId);
    } catch (error) {
        console.error('Error starting stream:', error);
    }
}

function connectWebSocket() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}${websocketPath}`;

    websocket = new WebSocket(wsUrl);

    websocket.onopen = function() {
        console.log('WebSocket connected');
        // Now that connection is open, send the start-stream message
        sendMessage({
            type: 'start-stream',
            streamId: currentStreamId,
        });
    };

    websocket.onmessage = function(event) {
        const message = JSON.parse(event.data);
        handleWebSocketMessage(message);
    };

    websocket.onclose = function() {
        console.log('WebSocket disconnected');
    };

    websocket.onerror = function(error) {
        console.error('WebSocket error:', error);
    };
}

// Handle WebSocket messages
function handleWebSocketMessage(message) {
    switch (message.type) {
        case 'stream-started':
            console.log('Stream started confirmation:', message);
            updateViewerCount(message.viewerCount || 0);
            break;

        case 'viewer-count':
            updateViewerCount(message.count);
            break;

        default:
            console.log('Unknown message type:', message.type);
    }
}

function sendMessage(message) {
    if (websocket && websocket.readyState === WebSocket.OPEN) {
        websocket.send(JSON.stringify(message));
    } else {
        console.error('WebSocket not connected');
    }
}

function stopStreaming() {
    if (websocket) {
        sendMessage({
            type: 'end-stream',
            streamId: currentStreamId
        });
        websocket.close();
        websocket = null;
    }

    console.log('Stream stopped');
}

// Update viewer count display
function updateViewerCount(count) {
    const viewerCountElement = document.getElementById('viewerCount');
    if (viewerCountElement) {
        viewerCountElement.innerHTML = `<img class="m-1 align-content-center" src="${eyeImagePath}" alt="viewcount">${count || 0}`;
    }
    console.log('Viewer count updated:', count);
}

// Initialize when page loads
document.addEventListener('DOMContentLoaded', () => {
    startStreaming();
    // Cleanup on page unload
    window.addEventListener('beforeunload', () => {
        if (websocket) {
            websocket.close();
        }
    });
});



// Only export the function if being used by Jest
if (typeof module !== 'undefined') {
    module.exports = { initializeMediaDevices, toggleMute, resetStreamingState };
}
