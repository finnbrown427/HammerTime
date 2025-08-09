/**
 * @jest-environment jsdom
 */

const { initializeMediaDevices,  startStreamTimer, updateStreamTimer } = require('../../../../../../../../main/resources/static/javascript/streaming.js');

describe('U7003 - AC3: Active Live Stream Video Preview Test', () => {
    beforeEach(() => {
        document.body.innerHTML = `
    <div id="livestreamBox" class="livestream_space mb-3">
            <video style="width: 100%; height: auto; object-fit: contain;" id="videoPreview" autoplay muted
                   playsinline></video>
            <p class="viewer-count p-1 small">Viewer count: 0</p>
            <p class="stream-timer p-1 small">00:00:00</p>
            <div style="position: absolute; bottom: 10px; right: 10px; z-index: 10;"></div>
            <div class="stream-controls">
                <button class="pause-stream-button">
                    <img src="/images/pause-icon.svg" alt="Pause">
                </button>
                <button class="mute-stream" id="mute-button">
                    <img id="mute-icon" src="/images/microphone-icon.svg" alt="Mute">
                </button>
            </div>
    </div>
    `;

        // Initialize global variables
        window.isMuted = false;

        const mockAudioTrack = {
            enabled: true
        };

        // Create a mock stream with the audio track
        const mockStream = {
            getTracks: jest.fn(() => [mockAudioTrack]),
            getVideoTracks: jest.fn(() => []),
            getAudioTracks: jest.fn(() => [mockAudioTrack])
        };

        global.localStream = mockStream;

        // Ensure navigator.mediaDevices exists and also mock getUserMedia
        if (!navigator.mediaDevices) {
            Object.defineProperty(navigator, 'mediaDevices', {
                writable: true,
                value: {
                    getUserMedia: jest.fn().mockResolvedValue(mockStream)
                }
            });
        } else {
            navigator.mediaDevices.getUserMedia = jest.fn().mockResolvedValue(mockStream);
        }
        // Reset mocks and set up stream
        jest.clearAllMocks();
    });

    function mockDateNow(value) {
        const spy = jest.spyOn(global.Date, 'now');
        spy.mockImplementation(() => value);
        return spy;
    }

    afterEach(() => {
        document.body.innerHTML = '';
        jest.resetAllMocks();
    });

    test('video preview element exists', () => {
        const videoPreview = document.getElementById('videoPreview');
        expect(videoPreview).not.toBeNull();
        expect(videoPreview.tagName.toLowerCase()).toBe('video');
    });

    test('video preview has correct attributes', () => {
        const videoPreview = document.getElementById('videoPreview');

        expect(videoPreview.getAttribute('autoplay')).toBe('');
        expect(videoPreview.getAttribute('muted')).toBe('');
        expect(videoPreview.hasAttribute('playsinline')).toBe(true);
    });

    test('video preview gets media stream when initialized', async () => {
        const videoPreview = document.getElementById('videoPreview');

        await initializeMediaDevices();

        expect(navigator.mediaDevices.getUserMedia).toHaveBeenCalledWith({
            video: true,
            audio: true
        });
        expect(videoPreview.srcObject).not.toBeNull();
        expect(videoPreview.style.transform).toBe('scaleX(-1)');
    });

    test('stream controls are present', () => {
        const pauseButton = document.querySelector('.pause-stream-button');
        const muteButton = document.querySelector('.mute-stream');

        expect(pauseButton).not.toBeNull();
        expect(muteButton).not.toBeNull();
    });

    test('viewer count element is present', () => {
        const viewerCount = document.querySelector('.viewer-count');
        expect(viewerCount).not.toBeNull();
        // TODO Change this to work with the actual viewer count logic
        expect(viewerCount.textContent).toContain('Viewer count: 0');
    });

    test('mute button on load is default state', () => {
        const muteButton = document.querySelector('.mute-stream');
        const muteIcon = muteButton.querySelector('img');

        // Initial state should be unmuted
        expect(muteIcon.src).toContain('microphone-icon.svg');
        expect(muteIcon.alt).toBe('Mute');
        expect(isMuted).toBe(false)
    })

    test('timer element exists in the DOM', () => {
        const timerElement = document.querySelector('.stream-timer');
        expect(timerElement).not.toBeNull();
        expect(timerElement.textContent).toBe('00:00:00');
    });

    test('timer starts with correct initial format', () => {
        const timerElement = document.createElement('p');
        timerElement.className = 'stream-timer';
        document.body.appendChild(timerElement);

        const mockDate = new Date(2067, 0, 1, 0, 0, 0);
        jest.spyOn(global.Date, 'now').mockImplementation(() => mockDate.getTime());

        startStreamTimer();

        expect(document.querySelector('.stream-timer').textContent).toBe('00:00:00');
    });

    test('timer updates correctly after time passes', () => {
        const startTime = new Date(2067, 0, 1, 0, 0, 0).getTime();
        const currentTime = new Date(2067, 0, 1, 0, 0, 10).getTime();

        mockDateNow(startTime);
        startStreamTimer();
        jest.clearAllTimers();
        mockDateNow(currentTime);
        updateStreamTimer();

        expect(document.querySelector('.stream-timer').textContent).toBe('00:00:10');
    });

    test('timer format handles hours correctly', () => {
        const startTime = new Date(2067, 0, 1, 0, 0, 0).getTime();
        mockDateNow(startTime);

        startStreamTimer();

        jest.clearAllTimers();

        const laterTime = new Date(2067, 0, 1, 3, 25, 45).getTime();
        mockDateNow(laterTime);

        updateStreamTimer();

        expect(document.querySelector('.stream-timer').textContent).toBe('03:25:45');
    });

    test('timer handles very long streams', () => {
        const startTime = new Date(2067, 0, 1, 0, 0, 0).getTime();
        mockDateNow(startTime);

        startStreamTimer();

        jest.clearAllTimers();

        const laterTime = new Date(2067, 0, 5, 4, 0, 0).getTime();
        mockDateNow(laterTime);

        updateStreamTimer();

        const formattedTime = document.querySelector('.stream-timer').textContent;
        expect(formattedTime).toContain('d');
    });
});