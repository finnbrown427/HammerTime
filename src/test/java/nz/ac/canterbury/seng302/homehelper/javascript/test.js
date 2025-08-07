/**
 * @jest-environment jsdom
 */

const { initializeMediaDevices } = require('../../../../../../../../main/resources/static/javascript/avCheck.js');

function createTestPage() {
    document.body.innerHTML = `
    <div id="app">
      <h1>Test Page</h1>
      <button id="test-button" class="btn btn-primary">Click Me</button>
    </div>
  `;
}

function handleButtonClick() {
    const button = document.getElementById('test-button');
    if (button) {
        button.textContent = 'Clicked!';
        button.setAttribute('data-clicked', 'true');
    }
}

describe('Button Tests', () => {
    beforeEach(() => {
        // Set up DOM before each test
        createTestPage();

        // Add event listener
        const button = document.getElementById('test-button');
        if (button) {
            button.addEventListener('click', handleButtonClick);
        }
    });

    afterEach(() => {
        document.body.innerHTML = '';
    });

    test('button exists on the page', () => {
        const button = document.getElementById('test-button');

        expect(button).not.toBeNull();
        expect(button).toBeTruthy();
        expect(button.tagName.toLowerCase()).toBe('button');
    });

    test('button has correct text content', () => {
        const button = document.getElementById('test-button');

        expect(button.textContent).toBe('Click Me');
    });

    test('button has correct CSS classes', () => {
        const button = document.getElementById('test-button');

        expect(button.className).toContain('btn');
        expect(button.className).toContain('btn-primary');
        expect(button.classList.contains('btn')).toBe(true);
        expect(button.classList.contains('btn-primary')).toBe(true);
    });

    test('button is clickable and responds to clicks', () => {
        const button = document.getElementById('test-button');

        expect(button.disabled).toBe(false);
        expect(button.hasAttribute('disabled')).toBe(false);

        button.click();

        expect(button.textContent).toBe('Clicked!');
        expect(button.getAttribute('data-clicked')).toBe('true');
    });

    test('button can be clicked multiple times', () => {
        const button = document.getElementById('test-button');
        const clickSpy = jest.fn();

        button.addEventListener('click', clickSpy);

        button.click();
        button.click();
        button.click();

        expect(clickSpy).toHaveBeenCalledTimes(3);
    });

    test('button has proper accessibility attributes', () => {
        const button = document.getElementById('test-button');

        expect(button.tabIndex).toBeGreaterThanOrEqual(0);

        expect(button.tagName.toLowerCase()).toBe('button');
    });

    test('button can receive focus', () => {
        const button = document.getElementById('test-button');

        button.focus();

        expect(document.activeElement).toBe(button);
    });
});


describe('U7001-AC11: Test Input Page Permissions', () => {
    beforeEach(() => {
        document.body.innerHTML = `
            <div class="stream-container">
                <video id="videoPreview" autoplay muted playsinline></video>
                <div id="errorMessage" class="error-message"></div>
                <button id="proceedToStream" class="stream-button" disabled>Start Streaming</button>
            </div>
        `;
    });

    afterEach(() => {
        document.body.innerHTML = '';
        jest.resetAllMocks();
    });

    test('should not allow proceeding when permissions are denied', async () => {
        // Mock getUserMedia to simulate permission denial
        navigator.mediaDevices = {
            getUserMedia: jest.fn().mockRejectedValue(new Error('Permission denied')),
        };

        await initializeMediaDevices();

        // Check that the proceed button is disabled and error message is displayed
        const proceedButton = document.getElementById('proceedToStream');
        expect(proceedButton.disabled).toBe(true);
        const errorMessage = document.getElementById('errorMessage');
        expect(errorMessage.textContent).toBe('Camera or microphone access was denied. Please refresh, enable permissions and try again.');
    });
});


const { togglePrivatePublicButtonIcon } = require('../../../../../../../../main/resources/static/javascript/profile');

function createTestProfilePage() {
    document.body.innerHTML = `
        <div id="profile-container">
            <div id="profile-visibility-div" class="profile-visibility-toggle" title="Mark my profile as private">
                <img id="visibility-icon" src="../../../../../../../../main/resources/static/images/profile_public_private_icons/public.svg" alt="Profile Visibility" />
            </div>
            <div class="profile-content">
                <h2>User Profile</h2>
                <p>Profile content goes here</p>
            </div>
        </div>
    `;
}