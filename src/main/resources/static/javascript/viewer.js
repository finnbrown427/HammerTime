let websocket = null;
let currentStreamId = streamId;
let hasEnded = false;
const donateButton = document.getElementById('donate-button');

// Initialize viewer
function initialiseViewer() {
    try {
        if (!currentStreamId) {
            console.error('No stream ID found in URL');
            return;
        }

        console.log('Joining stream:', currentStreamId);

        connectWebSocket();
    } catch (error) {
        console.error('Error initializing viewer:', error);
    }
}

// Connect to WebSocket server
function connectWebSocket() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}${websocketPath}`;

    websocket = new WebSocket(wsUrl);

    websocket.onopen = function() {
        console.log('WebSocket connected');
        // join the stream
        if (!isMockData) {
            console.log('Sending join-stream message for stream:', currentStreamId)
            sendMessage({
                type: 'join-stream',
                streamId: currentStreamId
            });
        } else {
            sendMessage({
                type: 'join-mock-stream',
                streamId: currentStreamId
            });
        }

    };

    websocket.onmessage = function(event) {
        console.log('WebSocket message Incoming:', event.data);
        const message = JSON.parse(event.data);
        handleWebSocketMessageViewer(message);
    };

    websocket.onclose = function() {
        console.log('WebSocket disconnected');


        // Attempt to reconnect after a short delay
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
function handleWebSocketMessageViewer(message) {
    switch (message.type) {
        case 'stream-joined':
            console.log('Successfully joined stream:', message);
            updateViewerCount(message.viewerCount);

            if (message.isPaused) {
                console.log("handling da pause")
                handlePause();
            }
            break;

        case 'stream-ended':
            console.log('Stream ended:', message.streamId);
            handleStreamEnded();
            break;

        case 'viewer-count':
            updateViewerCount(message.count);
            break;

        case 'stream-paused':
            console.log('Stream paused:', message.streamId);
            handlePause();
            break;

        case 'stream-resumed':
            console.log('Stream resumed:', message.streamId);
            handleResume();
            break;

        case 'new-donation':
            // TODO: do something with the new donation
            handleDonation(message)

            break;

        default:
            console.log('Unknown message type:', message.type);
    }
}

function handlePause() {
    if (!hasEnded) {
        console.log('Handling pause state as stream has not ended');
        const existingOverlay = document.querySelector('.paused-overlay');
        if (existingOverlay) {
            existingOverlay.remove();
        }

        const pausedOverlay = document.createElement('div');
        pausedOverlay.className = 'paused-overlay';
        pausedOverlay.textContent = 'Livestream Paused';
        document.getElementById('livestreamBox').appendChild(pausedOverlay);

        let pauseMusic = document.getElementById('pause-music')
        if (!pauseMusic) {
            pauseMusic = document.createElement('audio');
            pauseMusic.id = 'pause-music';

            const basePath = eyeImagePath.substring(0, eyeImagePath.lastIndexOf('/'));
            const rootPath = basePath.substring(0, basePath.lastIndexOf('/'));
            pauseMusic.src = `${rootPath}/audio/livestream-pause-music.mp3`;

        // Music from #Uppbeat (free for Creators!):
        //
        // https://uppbeat.io/t/kevin-macleod/monkeys-spinning-monkeys

            // pauseMusic.autoplay = true;
            pauseMusic.loop = true;
            pauseMusic.mute = true;
            document.body.appendChild(pauseMusic);

            const setupAudioInteraction = () => {
                if (!window.audioInteractionHandled) {
                    window.audioInteractionHandled = true;

                    const interactionHandler = () => {
                        pauseMusic.muted = false;
                        pauseMusic.play().catch(_ => console.log('Already playing'));

                        // Clean up event listeners
                        ['click', 'keydown', 'touchstart'].forEach(event => {
                            document.removeEventListener(event, interactionHandler);
                        });
                    };

                    // Listen for any user interaction
                    ['click', 'keydown', 'touchstart'].forEach(event => {
                        document.addEventListener(event, interactionHandler);
                    });
                }
            }

            pauseMusic.play()
                .then(() => {
                    pauseMusic.muted = false; // Try to unmute if play succeeds
                })
                .catch(error => {
                    console.error('Error playing pause music:', error);
                    setupAudioInteraction(); // Set up interaction handler if play fails
                });
        } else {
            pauseMusic.play().catch(error => {
                console.error('Error playing pause music:', error);
            });
        }
    }
    if (donateButton) {
        donateButton.disabled = true;
    }
    if (typeof confirmDonationModal !== 'undefined') {
        confirmDonationModal.hide?.();
    }
    if (typeof donationModal !== 'undefined') {
        donationModal.hide?.();
    }
}

function handleResume() {
    const pausedOverlay = document.querySelector('.paused-overlay');
    if (pausedOverlay) {
        pausedOverlay.style.display = 'none';
    }
    document.getElementById("videoPreview").style.display = 'block';

    const pauseMusic = document.getElementById('pause-music');
    if (pauseMusic) {
        pauseMusic.pause();
        pauseMusic.currentTime = 0; // restart song
    }

    if (donateButton) {
        donateButton.disabled = false;
    }
}

window.handlePause = handlePause;
window.handleResume = handleResume;

// Send message via WebSocket
function sendMessage(message) {
    if (websocket && websocket.readyState === WebSocket.OPEN) {
        websocket.send(JSON.stringify(message));
    } else {
        console.error('WebSocket not connected');
    }
}

function updateViewerCount(count) {
    const viewerCountElement = document.getElementById('viewerCount');
    if (viewerCountElement) {
        viewerCountElement.innerHTML = `<img class="m-1 align-content-center" src="${eyeImagePath}" alt="viewcount">${count || 0}`;
    }
    console.log('Viewer count:', count);
}

function handleStreamEnded() {
    hasEnded = true;

    const viewerCountElement = document.getElementById('viewerCount');
    if (viewerCountElement) {
        viewerCountElement.innerHTML = `<img class="m-1 align-content-center" src="${eyeImagePath}" alt="viewcount">0`;
    }

    // Show the end stream overlay
    const box = document.getElementById("livestreamBox");
    if (box.querySelector(".end-overlay")) {
        return; // overlay already exists
    }
    const username = document.getElementById("streamerUsername").textContent;

    const pausedOverlay = document.querySelector('.paused-overlay');
    if (pausedOverlay) {
        pausedOverlay.style.display = 'none';
    }

    const overlay = document.createElement("div");
    overlay.className = "end-overlay";
    overlay.textContent = `${username}'s livestream has concluded, thanks for watching!`;

    const pauseMusic = document.getElementById('pause-music');
    if (pauseMusic) {
        pauseMusic.parentNode.removeChild(pauseMusic);
    }

    box.appendChild(overlay);
}

function handleDonation(message) {
    const amount = message.amount
    const username = message.donorUsername
    const donationMessage = message.message
    console.log(amount + " " + username + " " + donationMessage)
    window.displayDonationOverlay(amount, username, donationMessage)
}

function cleanup() {
    if (websocket) {
        websocket.close();
        websocket = null;
    }
}

// Initialize when page loads
document.addEventListener('DOMContentLoaded', () => {
    initialiseViewer();
    window.addEventListener('beforeunload', cleanup);
});

if (typeof module !== 'undefined') {
    module.exports = { handleWebSocketMessageViewer, handlePause, handleResume };
}