let localStream = null;

async function initializeMediaDevices() {
    try {
        localStream = await navigator.mediaDevices.getUserMedia({
            video: true,
            audio: true
        });

        // Display video preview
        const videoPreview = document.getElementById('videoPreview');
        videoPreview.srcObject = localStream;
        videoPreview.style.transform = 'scaleX(-1)'; // Mirror effect
    } catch (error) {
        console.error('Error accessing media devices:', error);
        alert('Error accessing camera or microphone. Please ensure you have granted the necessary permissions.');
    }
}


document.addEventListener('DOMContentLoaded', () => {
    initializeMediaDevices();
});

// Only export the function if being used by Jest
if (typeof module !== 'undefined') {
    module.exports = { initializeMediaDevices };
}
