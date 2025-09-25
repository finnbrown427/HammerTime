let localStream = null;
let isMuted = false;
let startTime;
let totalPausedTime = 0;
let timerInterval = null;
let isPaused = false;
const playPauseButton = document.getElementById('play-pause-button');
const playPauseButtonIcon = document.getElementById('play-pause-button-icon');
const muteButton = document.getElementById('mute-button');
const pausedOverlay = document.getElementById('livestream-paused');
const videoPreview = document.getElementById('videoPreview');
let amMuted = false;
let liveStreamActiveStatus = 1; // Default to active
let shouldDisplayStream = true;
const twoSecondDelay = 2000; // 2 seconds in ms
const streamPausedStatus = 3; // Status code for a paused stream

let websocket = null;
let currentStreamId = streamId;

let isLivestreamErrored = window.isLivestreamErrored

// Expose websocket to global scope
window.streamWebSocket = null;

function updateServerStreamIsErrored(isErrored) {
    fetch(setIsErroredPath, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            'X-CSRF-TOKEN': csrf_token
        },
        body: new URLSearchParams({
            streamId: currentStreamId,
            isErrored: isErrored,
            shouldPauseStream: isErrored
        })
    }).catch(err => {console.log(err)
    })
}

function pauseStreamForError() {
    displayInputLossBanner(true);

    updateServerStreamIsErrored(true);
    playPauseButton.disabled = true;

    if (websocket && websocket.readyState === WebSocket.OPEN) {
        sendMessage({
            type: 'stream-paused',
            streamId: currentStreamId
        });
    } else {
    }

    playPauseButtonIcon.src = playPauseButtonIcon.src.replace('pause-icon.svg', 'play-icon.svg');
    playPauseButtonIcon.alt = "Play";

    pausedOverlay.style.display = 'flex';
    videoPreview.style.display = 'none';

    if (window.localVideoTrack && window.localAudioTrack) {
        window.localVideoTrack.setEnabled(false);
        if (!window.isMuted) {
            toggleMute();
        }
        muteButton.disabled = true;
    }
}

function togglePlayPause() {
    const isPaused = playPauseButtonIcon.alt === "Pause";


    if (isPaused) {
        if (websocket && websocket.readyState === WebSocket.OPEN) {
            sendMessage({
                type: 'stream-paused',
                streamId: currentStreamId
            });
        } else {
        }
        // Switch to play icon
        playPauseButtonIcon.src = playPauseButtonIcon.src.replace('pause-icon.svg', 'play-icon.svg');
        playPauseButtonIcon.alt = "Play";

        pausedOverlay.style.display = 'flex';
        videoPreview.style.display = 'none';

        muteButton.disabled = true;

        if (window.localVideoTrack) {
            window.localVideoTrack.setEnabled(false);
        }

        if (!isMuted || isLivestreamErrored) {
            toggleMute();
        }
    } else {
        if (websocket && websocket.readyState === WebSocket.OPEN) {
            sendMessage({
                type: 'stream-resumed',
                streamId: currentStreamId
            });
        } else {
        }
        // Switch to pause icon
        playPauseButtonIcon.src = playPauseButtonIcon.src.replace('play-icon.svg', 'pause-icon.svg');
        playPauseButtonIcon.alt = "Pause";

        pausedOverlay.style.display = 'none';
        videoPreview.style.display = 'block';

        const warningBanner = document.getElementById("livestream-ending-warning-banner")
        if (warningBanner.style.display === 'block') {
            warningBanner.style.display = 'none'
        }
        displayWarningBanner(false)

        if (window.localVideoTrack && window.localAudioTrack) {
            window.localVideoTrack.setEnabled(true);

            toggleMute();

            muteButton.disabled = false;
        }
    }
}

function toggleServerPlayPause() {
    fetch(togglePausePath, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            'X-CSRF-TOKEN': csrf_token
        },
        body: new URLSearchParams({
            streamId: currentStreamId,
            timePaused: !isPaused ? totalPausedTime : 0
        })
    }).catch(err => {console.log(err)
    })
}


async function initializeMediaDevices(shouldDisplayStream = true) {
    try {
        localStream = await navigator.mediaDevices.getUserMedia({
            video: true,
            audio: true
        });

        updateServerStreamIsErrored(false);

        // Display video preview
        const videoPreview = document.getElementById('videoPreview');
        if (!shouldDisplayStream || liveStreamActiveStatus === streamPausedStatus) {
            videoPreview.style.display = "none"
        } else {
            videoPreview.srcObject = localStream;
            videoPreview.style.transform = 'scaleX(-1)';
        }
    } catch (error) {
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
        isMuted = isLivestreamErrored? true : !isMuted;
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
    timerInterval = null;
    isPaused = false;
    isLivestreamErrored = false;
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
    let elapsedStreamTime = currentTime - startTime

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

async function startWebsocketStreaming() {
    if (!currentStreamId) {
        return;
    }
    try {
        connectWebSocket();
    } catch (error) {
    }
}

function connectWebSocket() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}${websocketPath}`;

    websocket = new WebSocket(wsUrl);
    window.streamWebSocket = websocket;

    websocket.onopen = function() {

        if (!isLivestreamErrored) {
            playPauseButton.disabled = false;
        }
        if (!amMuted) {
            muteButton.disabled = false;
        }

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
        window.streamWebSocket = null;
        setTimeout(() => {
            connectWebSocket();
        }, twoSecondDelay);
    };

    websocket.onerror = function(error) {
    };
}

// Handle WebSocket messages
function handleWebSocketMessageStreamer(message) {
    switch (message.type) {
        case 'stream-started':
            updateViewerCount(message.viewerCount || 0);
            break;

        case 'stream-already-active':
            // Redirect to discover page
            window.location.href = discoverLivestreamsPath;
            break;

        case 'viewer-count':
            updateViewerCount(message.count);
            break;

        case 'stream-pause-warning':
            displayWarningBanner();
            break;

        case "stream-pause-end":
            handleStreamEnd();
            updateViewerCount(0);
            break;
        case 'chat-message':
            if (window.displayChatMessage) {
                window.displayChatMessage(message.username, message.text, message.timestamp, message.profilePicture, message.donation);
            }
            break;

        case 'new-donation':
            handleDonation(message);
            break;

        default:
    }
}

function handleDonation(message){
    window.displayDonationOverlay(message.amount, message.donorUsername, message.message)
}

function displayInputLossBanner(shouldDisplay) {
    const inputLossBanner = document.getElementById("livestream-input-loss-banner")
    if (shouldDisplay) {
        inputLossBanner.style.display = 'block'
        inputLossBanner.innerHTML= `
                        Stream is paused, please check your connected devices and network. Click <a href=${streamInputLossPath}>here</a> to go back to your stream.
                       `
    } else {
        inputLossBanner.style.display = 'none'
    }
}

window.displayInputLossBanner = displayInputLossBanner;
window.updateServerStreamIsErrored = updateServerStreamIsErrored;

function displayWarningBanner (shouldDisplay = true) {
    const warningBanner = document.getElementById("livestream-ending-warning-banner")
    if (shouldDisplay) {
        warningBanner.style.display = 'block'
    } else {
        warningBanner.style.display = 'none'
    }

}

function sendMessage(message) {
    if (websocket && websocket.readyState === WebSocket.OPEN) {
        websocket.send(JSON.stringify(message));
    } else {
    }
}

function handleStreamEnd() {
    const endStreamForm = document.getElementById("endStreamForm");
    if (endStreamForm) {
        endStreamForm.submit();
    }
}

// Update viewer count display
function updateViewerCount(count) {
    const viewerCountElement = document.getElementById('viewerCount');
    if (viewerCountElement) {
        viewerCountElement.innerHTML = `<img class="m-1 align-content-center" src="${eyeImagePath}" alt="viewcount">${count || 0}`;
    }
}

function monitorMediaTracks() {
    if (!localStream) return;

// Monitor existing tracks for the 'ended' event
    localStream.getTracks().forEach(track => {
        track.addEventListener('ended', () => {
            const trackType = track.kind; // 'audio' or 'video'

            pauseStreamForError();
            toggleServerPlayPause();

            if (trackType === 'video') {
            } else if (trackType === 'audio') {
            }
        });
    });
}

async function getLivestreamActiveStatus() {
    fetch(getLivestreamStatusPath, {
        method : 'GET',
        headers: {
            'Accept': 'application/json'
        }
    }).then(
        response => response.json()
    ).then(data => {
        console.log("Fetched livestream active status:", data);
        liveStreamActiveStatus = data;
        shouldDisplayStream = data !== streamPausedStatus;
    })
}

function showLoadingOverlay(show = true) {
    const overlay = document.getElementById("loading-overlay");
    if (!overlay) return;
    overlay.style.display = show ? "flex" : "none";
}

// Initialize when page loads
document.addEventListener('DOMContentLoaded', () => {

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

    showLoadingOverlay(true)

    new Promise(resolve => setTimeout(resolve, twoSecondDelay))
        .then(() => getLivestreamActiveStatus())
        .then(() => initializeMediaDevices(shouldDisplayStream))
        .then(() => initializeAgora())
        .then(() => {
            if (liveStreamActiveStatus === streamPausedStatus) {
                const isAlreadyPaused = playPauseButtonIcon.alt === "Play";
                if (!isAlreadyPaused) {
                    if (isLivestreamErrored) {
                        isMuted = true;
                    }

                    togglePlayPause();
                    amMuted = true;
                }
            }

            showLoadingOverlay(false)
            startVisualizer()
            monitorMediaTracks();

    }).then(startWebsocketStreaming).then(window.captureThumbnail)
        .then(() => {
            return new Promise(resolve => setTimeout(resolve, twoSecondDelay))
        })
        .then(() => {
            window.addEventListener("beforeunload", () => { // cleanup on page unload
                navigator.sendBeacon(setIsErroredPath, new URLSearchParams({ // beacons are sent even if page is closed!! :fire emoji:
                    streamId: currentStreamId,
                    isErrored: true,
                    shouldPauseStream: true,
                    _csrf: csrf_token
                }));
            });
    });
    startStreamTimer();

    playPauseButton.addEventListener("click", () => {
        togglePlayPause()
        toggleServerPlayPause()
    });

    document.getElementById("mute-button").addEventListener("click", toggleMute);

    // Handle page unload
    window.addEventListener("beforeunload", () => {
        if (websocket) {
            websocket.close();
        }
    });


    // also using pagehide for better reliability
    window.addEventListener("pagehide", () => {
        if (websocket) {
            websocket.close();
        }
    });
});


// Only export the function if being used by Jest
if (typeof module !== 'undefined') {
    module.exports = { startStreamTimer, updateStreamTimer, toggleMute, resetStreamingState, handleWebSocketMessageStreamer};
}
