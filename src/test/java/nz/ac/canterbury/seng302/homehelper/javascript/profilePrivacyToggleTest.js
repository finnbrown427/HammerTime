/**
 * @jest-environment jsdom
 */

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
        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, true);

        expect(visibilityIcon.getAttribute('src')).toBe(privateImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');
    });

    test('should set public icon and tooltip when isPrivate is false', () => {
        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, false);

        expect(visibilityIcon.getAttribute('src')).toBe(publicImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');
    });

    test('should handle switching from private to public', () => {
        // start private
        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, true);

        expect(visibilityIcon.getAttribute('src')).toBe(privateImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');

        // switch to public
        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, false);

        expect(visibilityIcon.getAttribute('src')).toBe(publicImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');
    });

    test('should handle switching from public to private', () => {
        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, false);

        expect(visibilityIcon.getAttribute('src')).toBe(publicImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');

        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, true);

        expect(visibilityIcon.getAttribute('src')).toBe(privateImgPath);
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');
    });

    test('should handle multiple rapid toggles correctly', () => {
        const toggleStates = [true, false, true, false, true];

        toggleStates.forEach((isPrivate, _) => {
            togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, isPrivate);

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
        const customPrivatePath = '/assets/icons/placeholder.svg';
        const customPublicPath = '/assets/icons/placeholder2.svg';

        togglePrivatePublicButtonIcon(profileVisibilityDiv, customPrivatePath, customPublicPath, visibilityIcon, true);

        expect(visibilityIcon.getAttribute('src')).toBe(customPrivatePath);

        // test with custom public path
        togglePrivatePublicButtonIcon(profileVisibilityDiv, customPrivatePath, customPublicPath, visibilityIcon, false);

        expect(visibilityIcon.getAttribute('src')).toBe(customPublicPath);
    });

    test('should preserve other attributes on elements', () => {
        // add some additional attributes
        profileVisibilityDiv.setAttribute('class', 'profile-visibility-toggle custom-class');
        profileVisibilityDiv.setAttribute('data-test', 'visibility-toggle');
        visibilityIcon.setAttribute('alt', 'Profile Visibility Icon');
        visibilityIcon.setAttribute('class', 'icon-image');

        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, visibilityIcon, true);

        expect(profileVisibilityDiv.getAttribute('class')).toBe('profile-visibility-toggle custom-class');
        expect(profileVisibilityDiv.getAttribute('data-test')).toBe('visibility-toggle');
        expect(visibilityIcon.getAttribute('alt')).toBe('Profile Visibility Icon');
        expect(visibilityIcon.getAttribute('class')).toBe('icon-image');
    });

    test('should handle empty or null image paths', () => {
        const emptyPrivatePath = '';
        const nullPublicPath = null;

        togglePrivatePublicButtonIcon(profileVisibilityDiv, emptyPrivatePath, publicImgPath, visibilityIcon, true);

        expect(visibilityIcon.getAttribute('src')).toBe('');
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as public');

        togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, nullPublicPath, visibilityIcon, false);

        expect(visibilityIcon.getAttribute('src')).toBe('null');
        expect(profileVisibilityDiv.getAttribute('title')).toBe('Mark my profile as private');
    });

    test('should work with different htmls', () => {
        document.body.innerHTML = `
            <div class="user-settings">
                <span id="privacy-toggle" title="Current setting">
                    <img id="privacy-icon" src='../../../../../../../../main/resources/static/images/profile_public_private_icons/private.svg' />
                </span>
            </div>
        `;

        const privacyToggle = document.getElementById('privacy-toggle');
        const privacyIcon = document.getElementById('privacy-icon');

        togglePrivatePublicButtonIcon(privacyToggle, privateImgPath, publicImgPath, visibilityIcon, true);

        expect(privacyIcon.getAttribute('src')).toBe(privateImgPath);
        expect(privacyToggle.getAttribute('title')).toBe('Mark my profile as public');
    });
});
