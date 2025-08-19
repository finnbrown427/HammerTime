/**
 * @jest-environment jsdom
 */

global.streamId = "1";
eyeImagePath = "../../../../../../../../main/resources/static/images/eye-fill.svg";

const { handleWebSocketMessageViewer } = require('../../../../../../../../main/resources/static/javascript/viewer');
const { handleWebSocketMessageStreamer } = require('../../../../../../../../main/resources/static/javascript/streaming');

function createTestStreamerPage() {
    document.body.innerHTML = `
        <div id="stream-content">
            <div id="livestreamBox" class="livestream_space mb-3">
                <h2>Stream</h2>
                <p id="viewerCount" class="viewer-count p-1 m-1" style="color: black"><img class="m-1 align-content-center" src="../../../../../../../../main/resources/static/images/eye-fill.svg" alt="viewcount">   0</p>
                <p>Stream content goes here</p>
            </div>
        </div>
    `;
}

function createTestViewerPage() {
    document.body.innerHTML = `
       <div id="stream-content">
          <div id="livestreamBox" class="livestream_space mb-3">
            <h2>Viewer</h2>
            <p id="viewerCount" class="viewer-count p-1 m-1" style="color: black">
              <img class="m-1 align-content-center" src="../../../../../../../../main/resources/static/images/eye-fill.svg" alt="viewcount"> 0
            </p>
            <p>Viewer content goes here</p>
            <span id="streamerUsername">Alice</span>
          </div>
        </div>
    `;
}

describe('WebSocket Message Handling Tests', () => {
    beforeEach(() => {
        // Reset the document body before each test
        document.body.innerHTML = '';

    });

    afterEach(() => {
        // Clean up after each test
        document.body.innerHTML = '';
    });

    test('when viewer joins, refresh viewer count with the new value', () => {
        createTestViewerPage();
        const message = {
            type: 'stream-joined',
            viewerCount: 6
        };

        handleWebSocketMessageViewer(message);

        const viewerCountElement = document.getElementById('viewerCount');
        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('6');
    });

    test('when stream starts, viewer count message will set to 0 viewers', () => {
        createTestStreamerPage();
        const message = {
            type: 'stream-started',
            viewerCount: 0
        };

        handleWebSocketMessageStreamer(message);

        const viewerCountElement = document.getElementById('viewerCount');
        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('0');
    });

    test('when stream ends, viewer count should go to 0', () => {
        createTestViewerPage();
        const message = {
            type: 'stream-ended',
            streamId: '12345'
        };

        handleWebSocketMessageViewer(message);

        const viewerCountElement = document.getElementById('viewerCount');
        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('0');
    });

    test("test streamer view, start a stream with no viewers, a viewer joins, viewer count should update", () => {
        createTestStreamerPage();
        createTestViewerPage();

        // Simulate a streamer starting a stream
        const startMessage = {
            type: 'stream-started',
            viewerCount: 0
        };
        handleWebSocketMessageStreamer(startMessage);

        const streamerViewerCountElement = document.getElementById('viewerCount');
        expect(streamerViewerCountElement).not.toBeNull();
        expect(streamerViewerCountElement.innerHTML).toContain('0');

        // Simulate a few viewers joining the stream
        const joinMessage = {
            type: 'viewer-count',
            count: 152
        };
        handleWebSocketMessageStreamer(joinMessage);

        // Check that both streamer and viewer count are updated correctly
        expect(streamerViewerCountElement).not.toBeNull();
        expect(streamerViewerCountElement.innerHTML).toContain('152');
    })

    test('when a viewer joins, up to date viewer count is displayed, and the viewer count is updated', () => {
        createTestViewerPage();

        let message = {
            type: 'stream-joined',
            viewerCount: 10
        };
        handleWebSocketMessageViewer(message);

        const viewerCountElement = document.getElementById('viewerCount');
        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('10');


        message = {
            type: 'viewer-count',
            count: 9
        };
        handleWebSocketMessageViewer(message);

        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('9');

        message = {
            type: 'viewer-count',
            count: 15100
        };
        handleWebSocketMessageViewer(message);

        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('15100');
    })

    test('ensure that the eye icon is displayed in the viewer count', () => {
        createTestViewerPage();

        let message = {
            type: 'stream-joined',
            viewerCount: 5
        };
        handleWebSocketMessageViewer(message);

        const viewerCountElement = document.getElementById('viewerCount');
        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('<img class="m-1 align-content-center" src="../../../../../../../../main/resources/static/images/eye-fill.svg" alt="viewcount">');

        message = {
            type: 'viewer-count',
            count: 1000
        };
        handleWebSocketMessageViewer(message);

        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('<img class="m-1 align-content-center" src="../../../../../../../../main/resources/static/images/eye-fill.svg" alt="viewcount">');
    })

    test('ensure the eye icon is displayed in the streamer count', () => {
        createTestStreamerPage();

        let message = {
            type: 'stream-started',
            viewerCount: 0
        };
        handleWebSocketMessageStreamer(message);

        const viewerCountElement = document.getElementById('viewerCount');
        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('<img class="m-1 align-content-center" src="../../../../../../../../main/resources/static/images/eye-fill.svg" alt="viewcount">');

        message = {
            type: 'viewer-count',
            count: 1
        };
        handleWebSocketMessageStreamer(message);

        expect(viewerCountElement).not.toBeNull();
        expect(viewerCountElement.innerHTML).toContain('<img class="m-1 align-content-center" src="../../../../../../../../main/resources/static/images/eye-fill.svg" alt="viewcount">');
    })
});