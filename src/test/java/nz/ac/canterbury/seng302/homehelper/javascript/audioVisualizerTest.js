/**
 * @jest-environment jsdom
 */

describe('Audio Visualizer Tests', () => {
    let mockStream, mockAnalyser, mockAudioCtx, mockSource, canvas, canvasCtx;
    let startVisualizer;

    beforeEach(() => {
        jest.resetModules();
        jest.clearAllMocks();

        canvas = document.createElement('canvas');
        canvas.id = 'audioCanvas';
        canvas.width = 50;
        canvas.height = 150;

        canvasCtx = {
            clearRect: jest.fn(),
            fillRect: jest.fn(),
            fillStyle: '#000000'
        };
        canvas.getContext = jest.fn(() => canvasCtx);

        document.body.innerHTML = '';
        document.body.appendChild(canvas);

        mockStream = {
            id: 'mock-stream-id',
            active: true,
            getTracks: jest.fn(() => []),
            getAudioTracks: jest.fn(() => [{ kind: 'audio' }])
        };

        // Mock Web Audio API
        mockAnalyser = {
            fftSize: 64,
            frequencyBinCount: 32,
            getByteFrequencyData: jest.fn(),
            connect: jest.fn()
        };

        mockSource = {
            connect: jest.fn()
        };

        mockAudioCtx = {
            createMediaStreamSource: jest.fn(() => mockSource),
            createAnalyser: jest.fn(() => mockAnalyser),
            state: 'running'
        };

        global.AudioContext = jest.fn(() => mockAudioCtx);
        global.webkitAudioContext = jest.fn(() => mockAudioCtx);
        if (!global.navigator) {
            global.navigator = {};
        }

        global.navigator.mediaDevices = {
            getUserMedia: jest.fn().mockResolvedValue(mockStream)
        };

        global.requestAnimationFrame = jest.fn(callback => {
            setTimeout(callback, 16);
            return 1;
        });

        jest.spyOn(console, 'warn').mockImplementation(() => {});
        jest.spyOn(console, 'log').mockImplementation(() => {});

        const audioVisualizerModule = require('../../../../../../../../main/resources/static/javascript/./audioVisualizer');
        startVisualizer = audioVisualizerModule.startVisualizer;
    });

    afterEach(() => {
        jest.restoreAllMocks();
        document.body.innerHTML = '';
    });

    describe('Canvas and Web Audio API integration', () => {
        test('should handle missing canvas element gracefully', async () => {
            document.getElementById = jest.fn(() => null);

            expect(async () => {
                await startVisualizer();
                await new Promise(resolve => setTimeout(resolve, 0));
            }).not.toThrow();
        });

        test('should handle missing Web Audio API support', async () => {
            global.AudioContext = undefined;
            global.webkitAudioContext = undefined;

            expect(async () => {
                await startVisualizer();
                await new Promise(resolve => setTimeout(resolve, 0));
            }).not.toThrow();
        });

    });
});