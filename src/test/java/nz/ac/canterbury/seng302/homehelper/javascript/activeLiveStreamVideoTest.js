/**
 * @jest-environment jsdom
 */

global.streamId = "1";

const { initializeMediaDevices, startStreamTimer, updateStreamTimer, toggleMute, resetStreamingState, pauseTimer, unPauseTimer, getPauseState } = require('../../../../../../../../main/resources/static/javascript/streaming.js');

describe('U7003 - AC3: Active Live Stream Video Preview Test', () => {
    let mockAudioTrack;
    let mockStream;

    beforeEach(() => {
        // Reset streaming state
        resetStreamingState();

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

        // Clear any existing global localStream
        delete global.localStream;

        mockAudioTrack = {
            enabled: true,
            setEnabled: jest.fn(function (val) {
                this.enabled = val;
            })
        };

        window.localAudioTrack = mockAudioTrack;

        // Create a mock stream with the audio track
        mockStream = {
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
        // Reset global state
        delete global.localStream;
        delete window.isMuted;
        resetStreamingState();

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
        expect(viewerCount.textContent).toContain('Viewer count: 0');
    });

    test('mute button on load is default state', () => {
        const muteButton = document.querySelector('.mute-stream');
        const muteIcon = muteButton.querySelector('img');

        // Initial state should be unmuted
        expect(muteIcon.src).toContain('microphone-icon.svg');
        expect(muteIcon.alt).toBe('Mute');
        expect(window.isMuted).toBe(false);
    });

    test('mute button toggles audio track and audio bar', () => {
        const muteIcon = document.getElementById('mute-icon');

        // First toggle - should mute
        toggleMute();

        expect(mockAudioTrack.enabled).toBe(false);
        expect(muteIcon.src).toContain('microphone-muted-icon.svg');
        expect(muteIcon.alt).toBe('Unmute');
        expect(window.isMuted).toBe(true);

        // Second toggle - should unmute
        toggleMute();

        expect(mockAudioTrack.enabled).toBe(true);
        expect(muteIcon.src).toContain('microphone-icon.svg');
        expect(muteIcon.alt).toBe('Mute');
        expect(window.isMuted).toBe(false);
    });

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

    test('timer uses database start time when available', () => {
        const startTime = new Date(2023, 0, 1, 12, 0, 0).getTime();
        const currentTime = new Date(2023, 0, 1, 12, 30, 15).getTime();

        const dateSpy = mockDateNow(startTime);

        startStreamTimer();

        jest.clearAllTimers();

        dateSpy.mockImplementation(() => currentTime);

        updateStreamTimer();

        const timerText = document.querySelector('.stream-timer').textContent;
        expect(timerText).toMatch(/00:30:\d\d/);
    });

    test('pause the stream pauses the timer', () => {
        // Set up timer state first
        const startTime = new Date(2067, 0, 1, 0, 0, 0).getTime();
        mockDateNow(startTime);
        startStreamTimer();
        
        // Let some time pass
        jest.clearAllTimers();
        const currentTime = new Date(2067, 0, 1, 0, 0, 5).getTime();
        mockDateNow(currentTime);
        updateStreamTimer();
        
        // Verify timer is running
        expect(document.querySelector('.stream-timer').textContent).toBe('00:00:05');
        
        // Pause the timer
        pauseTimer();
        
        // Verify timer is paused (should show the same time)
        expect(document.querySelector('.stream-timer').textContent).toBe('00:00:05');
        
        // Verify pause state
        expect(getPauseState()).toBe(true);
    });

    test('unpausing the stream resumes the timer', () => {
        // Set up timer state first
        const startTime = new Date(2067, 0, 1, 0, 0, 0).getTime();
        mockDateNow(startTime);
        startStreamTimer();
        
        // Let some time pass
        jest.clearAllTimers();
        const currentTime = new Date(2067, 0, 1, 0, 0, 5).getTime();
        mockDateNow(currentTime);
        updateStreamTimer();
        
        // Verify timer is running
        expect(document.querySelector('.stream-timer').textContent).toBe('00:00:05');
        
        // Pause the timer
        pauseTimer();
        
        // Verify timer is paused
        expect(document.querySelector('.stream-timer').textContent).toBe('00:00:05');
        expect(getPauseState()).toBe(true);
        
        // Unpause the timer
        unPauseTimer();
        
        // Verify timer is unpaused
        expect(getPauseState()).toBe(false);
        
        // Let more time pass and verify timer continues
        jest.clearAllTimers();
        const laterTime = new Date(2067, 0, 1, 0, 0, 10).getTime();
        mockDateNow(laterTime);
        updateStreamTimer();
        
        // Timer should continue from where it left off (5 seconds) plus the new time (5 more seconds)
        expect(document.querySelector('.stream-timer').textContent).toBe('00:00:10');
    });

});