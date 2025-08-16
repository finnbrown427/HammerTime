let localStream = null;
let isMuted = false;
let startTime;
let pauseStartTime = null;
let totalPausedTime = 0;
let timerInterval = null;
let isPaused = false;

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
    if (window.localAudioTrack) {
        if (isMuted) {
            window.localAudioTrack.setEnabled(true);
        } else {
            window.localAudioTrack.setEnabled(false);
        }
        isMuted = !isMuted;
    }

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
    pauseStartTime = null;
    totalPausedTime = 0;
    timerInterval = null;
    isPaused = false;
}

function getPauseState() {
    return isPaused;
}

function pauseTimer() {
    pauseStartTime = Date.now();
    isPaused = true;

    if (timerInterval) {
        clearInterval(timerInterval);
        timerInterval = null;
    }
}

function unPauseTimer() {
    if (pauseStartTime) {
        totalPausedTime += Date.now() - pauseStartTime;
        pauseStartTime = null;
        isPaused = false;

        // restart timer interval with updated time
        updateStreamTimer();
        timerInterval = setInterval(updateStreamTimer, 1000);

        console.log('Timer resumed');
    }
}

function startStreamTimer() {
    // If we have a start time from the database use it, otherwise use the current time
    startTime = (typeof streamStartTime !== 'undefined' && streamStartTime)
        ? streamStartTime
        : Date.now();
    updateStreamTimer();
    timerInterval = setInterval(updateStreamTimer, 1000);
}

function updateStreamTimer() {
    const currentTime = Date.now();
    let elapsedStreamTime = currentTime - startTime - totalPausedTime;

    // If currently paused, don't include the current pause duration
    if (isPaused && pauseStartTime) {
        elapsedStreamTime = pauseStartTime - startTime - totalPausedTime;
    }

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
        handleWebSocketMessageStreamer(message);
    };

    websocket.onclose = function() {
        console.log('WebSocket disconnected');
        setTimeout(() => {
            console.log('Attempting to reconnect WebSocket...');
            connectWebSocket();
        }, 2000);
    };

    websocket.onerror = function(error) {
        console.error('WebSocket error:', error);
    };
}

// Handle WebSocket messages
function handleWebSocketMessageStreamer(message) {
    switch (message.type) {
        case 'stream-started':
            console.log('Stream started confirmation:', message);
            updateViewerCount(message.viewerCount || 0);
            break;

        case 'viewer-count':
            updateViewerCount(message.count);
            break;

        default:
            console.log('Unknown websocket message type:', message.type);
    }
}

function sendMessage(message) {
    if (websocket && websocket.readyState === WebSocket.OPEN) {
        console.log('Sending websocket message:', message);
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

    function togglePlayPause() {
        const isPaused = playPauseButtonIcon.alt === "Pause";

        console.log(isPaused ? 'Pausing stream' : 'Resuming stream');

        if (isPaused) {
            if (websocket && websocket.readyState === WebSocket.OPEN) {
                sendMessage({
                    type: 'stream-paused',
                    streamId: currentStreamId
                });
                console.log('Sent pause message via WebSocket');
            } else {
                console.error('WebSocket not connected, cannot send pause message');
            }

            // Switch to play icon
            playPauseButtonIcon.src = playPauseButtonIcon.src.replace('pause-icon.svg', 'play-icon.svg');
            playPauseButtonIcon.alt = "Play";

            pausedOverlay.style.display = 'flex';
            videoPreview.style.display = 'none';

            pauseTimer();

            if (window.localVideoTrack && window.localAudioTrack) {
                window.localVideoTrack.setEnabled(false);
                if (!window.isMuted) {
                    toggleMute();
                } else {
                    mutedPriorToPause = true;
                }
                muteButton.disabled = true;
            }
        } else {
            if (websocket && websocket.readyState === WebSocket.OPEN) {
                sendMessage({
                    type: 'stream-resumed',
                    streamId: currentStreamId
                });
                console.log('Sent resume message via WebSocket');
            } else {
                console.error('WebSocket not connected, cannot send resume message');
            }

            // Switch to pause icon
            playPauseButtonIcon.src = playPauseButtonIcon.src.replace('play-icon.svg', 'pause-icon.svg');
            playPauseButtonIcon.alt = "Pause";

            pausedOverlay.style.display = 'none';
            videoPreview.style.display = 'block';

            unPauseTimer()

            if (window.localVideoTrack && window.localAudioTrack) {
                window.localVideoTrack.setEnabled(true);
                if (mutedPriorToPause) {
                    mutedPriorToPause = false;
                } else {
                    toggleMute();
                }
                muteButton.disabled = false;
            }
        }

        const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');

        fetch(togglePausePath, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                'X-CSRF-TOKEN': csrfToken || ''
            },
            body: new URLSearchParams({
                streamId: currentStreamId,
                timePaused: !isPaused ? totalPausedTime : 0
            })
        }).catch(err => {
            console.error('Error toggling pause state:', err);
        })
    }

    const playPauseButton = document.getElementById('play-pause-button');
    const playPauseButtonIcon = document.getElementById('play-pause-button-icon');
    const muteButton = document.getElementById('mute-button');
    const pausedOverlay = document.getElementById('livestream-paused');
    const videoPreview = document.getElementById('videoPreview');
    let mutedPriorToPause = false;

    playPauseButton.addEventListener("click", togglePlayPause);

    window.addEventListener("beforeunload", () => { // cleanup on page unload
        navigator.sendBeacon(toggleStreamOpenPath, new URLSearchParams({ // beacons are sent even if page is closed!! :fire emoji:
            streamId: currentStreamId,
            _csrf: csrf_token
        }));
    });
});


// Only export the function if being used by Jest
if (typeof module !== 'undefined') {
    module.exports = { initializeMediaDevices, startStreamTimer, updateStreamTimer, toggleMute, resetStreamingState, handleWebSocketMessageStreamer, pauseTimer, unPauseTimer, getPauseState };
}
