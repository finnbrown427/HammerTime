/**
 * @jest-environment jsdom
 */

global.streamId = "1";
eyeImagePath = "../../../../../../../../main/resources/static/images/eye-fill.svg";

const { handleWebSocketMessageViewer } = require('../../../../../../../../main/resources/static/javascript/viewer');

function createTestViewerPage() {
    document.body.innerHTML = `
    <div id="livestreamBox"></div>
    <span id="streamerUsername">Alice</span>
    <div id="viewerCount"></div>
  `;
    global.eyeImagePath = '/img/eye.svg';
}

test('when stream ends, viewer count goes to 0 and end overlay is shown with username', () => {
    createTestViewerPage();

    const message = { type: 'stream-ended', streamId: '12345' };
    handleWebSocketMessageViewer(message);

    const viewerCountElement = document.getElementById('viewerCount');
    expect(viewerCountElement).not.toBeNull();
    expect(viewerCountElement.innerHTML).toContain('0');

    const box = document.getElementById('livestreamBox');
    const overlay = box.querySelector('.end-overlay');
    expect(overlay).not.toBeNull();

    expect(overlay.textContent).toMatch(/Alice's livestream has concluded/i);
});

test('stream-ended does not create duplicate overlays', () => {
    createTestViewerPage();

    const msg = { type: 'stream-ended', streamId: '12345' };
    handleWebSocketMessageViewer(msg);
    handleWebSocketMessageViewer(msg); // called twice

    const overlays = document.querySelectorAll('#livestreamBox .end-overlay');
    expect(overlays.length).toBe(1);
});