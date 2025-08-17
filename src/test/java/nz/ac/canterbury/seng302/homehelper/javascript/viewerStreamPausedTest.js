/**
 * @jest-environment jsdom
 */

global.streamId = "1";
eyeImagePath = "../../../../../../../../main/resources/static/images/eye-fill.svg";

const { handleWebSocketMessageViewer, handlePause, handleResume } = require('../../../../../../../../main/resources/static/javascript/viewer');

describe('Livestream Pause Screen Tests', () => {

    let autoplayValue = false;
    let loopValue = false;
    let currentTimeValue = 0;

    beforeAll(() => {
        HTMLMediaElement.prototype.play = jest.fn().mockImplementation(() => Promise.resolve());
        HTMLMediaElement.prototype.pause = jest.fn();

        Object.defineProperty(HTMLMediaElement.prototype, 'currentTime', {
            get: jest.fn().mockImplementation(() => currentTimeValue),
            set: jest.fn().mockImplementation(value => { currentTimeValue = value; })
        });

        Object.defineProperty(HTMLMediaElement.prototype, 'autoplay', {
            get: jest.fn().mockImplementation(() => autoplayValue),
            set: jest.fn().mockImplementation(value => { autoplayValue = value; })
        });

        Object.defineProperty(HTMLMediaElement.prototype, 'loop', {
            get: jest.fn().mockImplementation(() => loopValue),
            set: jest.fn().mockImplementation(value => { loopValue = value; })
        });
    });

    beforeEach(() => {
        autoplayValue = false;
        loopValue = false;
        currentTimeValue = 0;

        document.body.innerHTML = `
        <div id="livestreamBox" class="livestream_space mb-3">
            <video id="videoPreview" style="display: block;"></video>
            <p id="viewerCount" class="viewer-count p-1 m-1">
                <img class="m-1 align-content-center" src="${eyeImagePath}" alt="viewcount"> 0
            </p>
            <span id="streamerUsername">TestStreamer</span>
        </div>
        `;
    });

    afterEach(() => {
        document.body.innerHTML = '';
        const pauseMusic = document.getElementById('pause-music');
        if (pauseMusic) {
            pauseMusic.parentNode.removeChild(pauseMusic);
        }
        jest.clearAllMocks();
    });

    test('handlePause creates overlay', () => {
        handlePause();

        const overlay = document.querySelector('.paused-overlay');
        expect(overlay).not.toBeNull();
        expect(overlay.textContent).toBe('Livestream Paused');
        expect(overlay.style.display).not.toBe('none');
    });

    test('handlePause creates audio element for pause music', () => {
        handlePause();

        const pauseMusic = document.getElementById('pause-music');
        expect(pauseMusic).not.toBeNull();
        expect(pauseMusic.tagName.toLowerCase()).toBe('audio');
        expect(pauseMusic.src).toContain('livestream-pause-music.mp3');
        expect(pauseMusic.autoplay).toBe(true);
        expect(pauseMusic.loop).toBe(true);
        expect(HTMLMediaElement.prototype.play).toHaveBeenCalled();
    });

    test('video element is shown when stream is resumed', () => {
        handlePause();

        const video = document.getElementById('videoPreview');
        video.style.display = 'none';

        handleResume();

        expect(video.style.display).toBe('block');
    });

    test('video is shown when stream is resumed', () => {
        handlePause();

        const video = document.getElementById('videoPreview');
        video.style.display = 'none';

        handleResume();

        expect(video.style.display).toBe('block');
    });

    test('WebSocket "stream-paused" message triggers pause overlay', () => {
        const message = {
            type: 'stream-paused',
            streamId: '1'
        };

        handleWebSocketMessageViewer(message);

        const overlay = document.querySelector('.paused-overlay');
        expect(overlay).not.toBeNull();
        expect(overlay.textContent).toBe('Livestream Paused');
    });

    test('WebSocket "stream-resumed" message hides pause overlay', () => {
        handlePause();

        const message = {
            type: 'stream-resumed',
            streamId: '1'
        };

        handleWebSocketMessageViewer(message);

        const overlay = document.querySelector('.paused-overlay');
        expect(overlay.style.display).toBe('none');
    });
});