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

describe('togglePrivatePublicButtonIcon Tests', () => {
    let profileVisibilityDiv;
    let visibilityIcon;
    const privateImgPath = '../../../../../../../../main/resources/static/images/profile_public_private_icons/private.svg';
    const publicImgPath = '../../../../../../../../main/resources/static/images/profile_public_private_icons/public.svg';

    beforeEach(() => {
        // Set up DOM before each test
        createTestProfilePage();

        profileVisibilityDiv = document.getElementById('profile-visibility-div');
        visibilityIcon = document.getElementById('visibility-icon');
    });

    afterEach(() => {
        document.body.innerHTML = '';
    });

    test('DOM elements exist and are properly set up', () => {
        expect(profileVisibilityDiv).not.toBeNull();
        expect(visibilityIcon).not.toBeNull();
        expect(profileVisibilityDiv.tagName.toLowerCase()).toBe('div');
        expect(visibilityIcon.tagName.toLowerCase()).toBe('img');
    });

    test('should set private icon and tooltip when isPrivate is true', () => {
        // Act
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            publicImgPath,
            visibilityIcon,
            true
        );

        // Assert
        expect(visibilityIcon.getAttribute('src')).toBe(privateImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');
    });

    test('should set public icon and tooltip when isPrivate is false', () => {
        // Act
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            publicImgPath,
            visibilityIcon,
            false
        );

        // Assert
        expect(visibilityIcon.getAttribute('src')).toBe(publicImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');
    });

    test('should handle switching from private to public', () => {
        // Start as private
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            publicImgPath,
            visibilityIcon,
            true
        );

        expect(visibilityIcon.getAttribute('src')).toBe(privateImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');

        // Switch to public
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            publicImgPath,
            visibilityIcon,
            false
        );

        expect(visibilityIcon.getAttribute('src')).toBe(publicImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');
    });

    test('should handle switching from public to private', () => {
        // Start as public
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            publicImgPath,
            visibilityIcon,
            false
        );

        expect(visibilityIcon.getAttribute('src')).toBe(publicImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');

        // Switch to private
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            publicImgPath,
            visibilityIcon,
            true
        );

        expect(visibilityIcon.getAttribute('src')).toBe(privateImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');
    });

    test('should handle multiple rapid toggles correctly', () => {
        const toggleStates = [true, false, true, false, true];

        toggleStates.forEach((isPrivate, index) => {
            togglePrivatePublicButtonIcon(
                profileVisibilityDiv,
                privateImgPath,
                publicImgPath,
                visibilityIcon,
                isPrivate
            );

            if (isPrivate) {
                expect(visibilityIcon.getAttribute('src')).toBe(privateImgPath);
                expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');
            } else {
                expect(visibilityIcon.getAttribute('src')).toBe(publicImgPath);
                expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');
            }
        });
    });

    test('should work with different image paths', () => {
        const customPrivatePath = '/assets/icons/lock.svg';
        const customPublicPath = '/assets/icons/globe.svg';

        // Test with custom private path
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            customPrivatePath,
            customPublicPath,
            visibilityIcon,
            true
        );

        expect(visibilityIcon.getAttribute('src')).toBe(customPrivatePath);

        // Test with custom public path
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            customPrivatePath,
            customPublicPath,
            visibilityIcon,
            false
        );

        expect(visibilityIcon.getAttribute('src')).toBe(customPublicPath);
    });

    test('should preserve other attributes on elements', () => {
        // Add some additional attributes
        profileVisibilityDiv.setAttribute('class', 'profile-visibility-toggle custom-class');
        profileVisibilityDiv.setAttribute('data-test', 'visibility-toggle');
        visibilityIcon.setAttribute('alt', 'Profile Visibility Icon');
        visibilityIcon.setAttribute('class', 'icon-image');

        // Toggle the icon
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            publicImgPath,
            visibilityIcon,
            true
        );

        // Check that other attributes are preserved
        expect(profileVisibilityDiv.getAttribute('class')).toBe('profile-visibility-toggle custom-class');
        expect(profileVisibilityDiv.getAttribute('data-test')).toBe('visibility-toggle');
        expect(visibilityIcon.getAttribute('alt')).toBe('Profile Visibility Icon');
        expect(visibilityIcon.getAttribute('class')).toBe('icon-image');
    });

    test('should handle empty or null image paths', () => {
        const emptyPrivatePath = '';
        const nullPublicPath = null;

        // Test with empty private path
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            emptyPrivatePath,
            publicImgPath,
            visibilityIcon,
            true
        );

        expect(visibilityIcon.getAttribute('src')).toBe('');
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');

        // Test with null public path - should convert to string
        togglePrivatePublicButtonIcon(
            profileVisibilityDiv,
            privateImgPath,
            nullPublicPath,
            visibilityIcon,
            false
        );

        expect(visibilityIcon.getAttribute('src')).toBe('null');
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');
    });

    test('should work with different DOM element structures', () => {
        // Create a different HTML structure
        document.body.innerHTML = `
            <div class="user-settings">
                <span id="privacy-toggle" title="Current setting">
                    <img id="privacy-icon" src="/default.png" />
                </span>
            </div>
        `;

        const privacyToggle = document.getElementById('privacy-toggle');
        const privacyIcon = document.getElementById('privacy-icon');

        // Test with different elements
        togglePrivatePublicButtonIcon(
            privacyToggle,
            privateImgPath,
            publicImgPath,
            privacyIcon,
            true
        );

        expect(privacyIcon.getAttribute('src')).toBe(privateImgPath);
        expect(privacyToggle.getAttribute('title')).toBe('Mark my profile as public');
    });
});
