const video = document.getElementById('videoPreview');
const canvas = document.createElement('canvas');
const context = canvas.getContext('2d');

function updateThumbnail(blob) {
    const formData = new FormData();
    formData.append("imageData", blob, "thumbnail.png"); // looks like a file
    formData.append("livestreamID", livestreamId);

    fetch(uploadImageURL, {
        method: "POST",
        body: formData
        })
        .then(response => response.json())
        .then(data => console.log(data))
        .catch(err => console.error(err));
}


function captureThumbnail() {
    if (window.localVideoTrack.enabled) {
        canvas.width = video.videoWidth;
        canvas.height = video.videoHeight;

        // this flips the image and then draws it so that it is displayed consistently
        context.save();
        context.translate(canvas.width, 0);
        context.scale(-1, 1);
        context.drawImage(video, 0, 0, canvas.width, canvas.height);
        context.restore();

        canvas.toBlob(blob => {
            updateThumbnail(blob);
        }, "image/png");
    }
}

//Capture new thumbnail every 30 seconds continuously
setInterval(captureThumbnail, 30000);

window.captureThumbnail = captureThumbnail

if (typeof module !== 'undefined') {
    module.exports = {captureThumbnail, updateThumbnail}
}