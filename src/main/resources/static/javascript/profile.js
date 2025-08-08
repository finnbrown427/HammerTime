function togglePrivatePublicButtonIcon(profileVisibilityDiv, privateImgPath, publicImgPath, image, isPrivate) {
    if (isPrivate) {
        image.setAttribute('src', privateImgPath);
        profileVisibilityDiv.setAttribute('title', 'Mark my profile as public');
    } else {
        image.setAttribute('src', publicImgPath);
        profileVisibilityDiv.setAttribute('title', 'Mark my profile as private');
    }
}

// Only export the function if being used by Jest
if (typeof module !== 'undefined') {
    module.exports = { togglePrivatePublicButtonIcon };
}