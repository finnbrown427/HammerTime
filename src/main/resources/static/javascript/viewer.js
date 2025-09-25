let websocket = null;
let currentStreamId = streamId;
let hasEnded = false;
const donateButton = document.getElementById('donate-button');
let isPaused = false;
const twoSecondDelay = 2000; // 2 seconds in ms

window.streamWebSocket = null;

// Initialize viewer
function initialiseViewer() {
    try {
        if (!currentStreamId) {
            return;
        }
        connectWebSocket();
    } catch (error) {
    }
}

// Connect to WebSocket server
function connectWebSocket() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}${websocketPath}`;

    websocket = new WebSocket(wsUrl);
    window.streamWebSocket = websocket;

    websocket.onopen = function() {
        // join the stream
        if (!isMockData) {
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
        const message = JSON.parse(event.data);
        handleWebSocketMessageViewer(message);
    };

    websocket.onclose = function() {
        window.streamWebSocket = null;
        // Attempt to reconnect after a short delay
        setTimeout(() => {
            connectWebSocket();
        }, twoSecondDelay);
    };

    websocket.onerror = function(error) {
    };
}

function retryConnection() {
    if (websocket) {
        websocket.close();
        websocket = null;
        window.streamWebSocket = null;
    }

    // retry to connect after 2 seconds
    setTimeout(() => {
        if (!hasEnded) {
            connectWebSocket();
        }
    }, twoSecondDelay);
}

// Handle WebSocket messages
function handleWebSocketMessageViewer(message) {
    console.log("Received WebSocket message:", message);
    switch (message.type) {
        case 'stream-not-found':
            retryConnection();
            break;
        case 'stream-joined':
            updateViewerCount(message.viewerCount);

            if (message.isPaused) {
                handlePause();
            }
            break;

        case 'stream-ended':
            handleStreamEnded();
            break;

        case 'viewer-count':
            updateViewerCount(message.count);
            break;

        case 'stream-paused':
            handlePause();
            break;

        case 'stream-resumed':
            handleResume();
            break;

        case 'send-chat':
            break;

        case 'chat-message':
            if (window.displayChatMessage) {
                window.displayChatMessage(message.username, message.text, message.timestamp, message.profilePicture, message.donation);
            }
            break;

        case 'new-donation':
            // TODO: do something with the new donation
            handleDonation(message)

            break;

        default:
    }
}

function handlePause() {
    if (!hasEnded) {
        isPaused = true;
        console.log("Handling pause");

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

            pauseMusic.loop = true;
            pauseMusic.mute = true;
            document.body.appendChild(pauseMusic);

            const setupAudioInteraction = () => {
                if (!window.audioInteractionHandled) {
                    window.audioInteractionHandled = true;

                    const interactionHandler = () => {
                        if (isPaused) {
                            pauseMusic.muted = false;
                            pauseMusic.play().catch(_ => console.log('Already playing'));
                        }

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
                    if (isPaused) pauseMusic.muted = false; // Try to unmute if play succeeds
                })
                .catch(error => {
                    setupAudioInteraction(); // Set up interaction handler if play fails
                });
        } else if (isPaused) {
            pauseMusic.play().catch(() => {});
        }
    }

    disableAndHideDonations();
}

function disableAndHideDonations() {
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
    console.log("Handling resume");
    isPaused = false;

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
    }
}

function updateViewerCount(count) {
    const viewerCountElement = document.getElementById('viewerCount');
    if (viewerCountElement) {
        viewerCountElement.innerHTML = `<img class="m-1 align-content-center" src="${eyeImagePath}" alt="viewcount">${count || 0}`;
    }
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

    disableAndHideDonations();

    const chatInput = document.getElementById('chatMessageInput');
    const chatInputButton = document.getElementById('sendMessageBtn');
    const chatInputMobile = document.getElementById('mobileChatMessageInput');
    const chatInputMobileButton = document.getElementById('mobileSendMessageBtn');

    if (chatInput && chatInputMobile) {
        chatInput.value = "";
        chatInput.disabled = true;
        chatInputMobile.value = "";
        chatInputMobile.disabled = true;
    }

    if (chatInputButton && chatInputMobileButton) {
        chatInputButton.disabled = true;
        chatInputMobileButton.disabled = true;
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
const videoElement = document.getElementById("videoPreview");

// Initialize when page loads
document.addEventListener('DOMContentLoaded', () => {
    initialiseViewer();
    window.addEventListener('beforeunload', cleanup);

    videoElement.addEventListener('click', () => {
        videoElement.play();
    })

});

if (typeof module !== 'undefined') {
    module.exports = { handleWebSocketMessageViewer, handlePause, handleResume };
}