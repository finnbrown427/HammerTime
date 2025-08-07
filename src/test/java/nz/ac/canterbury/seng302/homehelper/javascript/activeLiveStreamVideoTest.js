/**
 * @jest-environment jsdom
 */

const { initializeMediaDevices } = require('../../../../../../../../main/resources/static/javascript/streaming.js');

describe('U7003 - AC3: Active Live Stream Video Preview Test', () => {
    beforeEach(() => {
        document.body.innerHTML = `
        <div id="livestreamBox" class="livestream_space">
            <video style="width: 100%; height: 100%;" id="videoPreview" autoplay muted playsinline></video>
            <p class="viewer-count p-1">Viewer count: 0</p>
            <div class="sound-bar"></div>
            <div class="stream-controls">
                <button class="pause-stream-button">
                    <img src="/images/pause-icon.svg" alt="Pause">
                </button>
                <button class="mute-stream">
                    <img src="/images/microphone-icon.svg" alt="Mute">
                </button>
            </div>
        </div>
        `;

        // Reset mocks and set up stream
        jest.clearAllMocks();

        const mockStream = {
            getTracks: jest.fn(() => []),
            getVideoTracks: jest.fn(() => []),
            getAudioTracks: jest.fn(() => [])
        };

        // Ensure navigator.mediaDevices exists and also mock getUserMedia
        if (!navigator.mediaDevices) {
            Object.defineProperty(navigator, 'mediaDevices', {
                writable: true,
                value: {
                    getUserMedia: jest.fn()
                }
            });
        }

        navigator.mediaDevices.getUserMedia.mockResolvedValue(mockStream);
    });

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
});
