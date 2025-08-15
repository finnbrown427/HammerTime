let websocket = null;
let currentStreamId = streamId;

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
        console.log('WebSocket disconnected');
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
            break;

        case 'stream-ended':
            console.log('Stream ended:', message.streamId);
            handleStreamEnded();
            break;

        case 'viewer-count':
            updateViewerCount(message.count);
            break;

        default:
            console.log('Unknown message type:', message.type);
    }
}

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

    const overlay = document.createElement("div");
    overlay.className = "end-overlay";
    overlay.textContent = `${username}'s livestream has concluded, thanks for watching!`;

    box.appendChild(overlay);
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
    module.exports = { handleWebSocketMessageViewer };
}