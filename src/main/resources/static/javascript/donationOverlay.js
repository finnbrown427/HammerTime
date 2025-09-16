window.displayDonationOverlay = function (amount, username, message) {
    const canvas = document.getElementById('donationCanvas');
    const canvasCtx = canvas.getContext('2d');
    const videoPreview = document.getElementById('videoPreview');
    const videoRect = videoPreview.getBoundingClientRect()
    const width = videoRect.width;
    const height = videoRect.height;

    canvas.width = width
    canvas.height = height

    let startTime = null;
    let animationFrameId;

    function formatMessage(message) {
        const maxLineLength = 50;
        const lines = [];

        for (let i = 0; i < message.length; i += maxLineLength) {
            lines.push(message.substring(i, i + maxLineLength));
        }
        return lines;
    }

    function draw(timestamp) {
        if (!startTime) startTime = timestamp;
        const elapsed = timestamp - startTime;

        canvasCtx.clearRect(0, 0, width, height);

        // Semi-transparent background
        canvasCtx.globalAlpha = 0.5;
        canvasCtx.fillStyle = 'black';
        canvasCtx.fillRect(0, 0, width, height);

        // Font sizes and line height
        const donationFontSize = 30;
        const messageFontSize = 20;
        const lineHeight = 25;
        const topPadding = 20; // padding from top if pushed up

        const lines = formatMessage(message);
        const totalTextHeight = donationFontSize + 10 + lines.length * lineHeight;

        // Default start Y to vertically center the whole block
        let startY = (height - totalTextHeight) / 2 + donationFontSize / 2;

        const bottomOfBlock = startY + donationFontSize / 2 + 10 + (lines.length - 1) * lineHeight + messageFontSize / 2;

        // If block overflows below canvas, shift it up so it fits
        if (bottomOfBlock > height - topPadding) {
            startY -= (bottomOfBlock - (height - topPadding));
            if (startY < topPadding + donationFontSize / 2) {
                startY = topPadding + donationFontSize / 2; // ensure it doesn't go above top padding
            }
        }

        canvasCtx.globalAlpha = 1.0;
        canvasCtx.fillStyle = 'white';
        canvasCtx.font = `${donationFontSize}px Arial`;
        canvasCtx.textAlign = 'center';
        canvasCtx.textBaseline = 'middle';
        canvasCtx.fillText(`${username} donated $${amount}`, width / 2, startY);

        canvasCtx.font = `${messageFontSize}px Arial`;
        let messageY = startY + donationFontSize / 2 + 10;

        lines.forEach(line => {
            canvasCtx.fillText(line, width / 2, messageY);
            messageY += lineHeight;
        });

        if (elapsed < Math.max(5000, lines.length * 500)) {
            animationFrameId = requestAnimationFrame(draw);
        } else {
            canvasCtx.clearRect(0, 0, width, height);
            cancelAnimationFrame(animationFrameId);
        }
    }

    requestAnimationFrame(draw);
};

window.addEventListener('resize', () => {
    // Recalculate canvas size when window resizes
    const video = document.getElementById('videoPreview');
    const canvas = document.getElementById('donationCanvas');
    const rect = video.getBoundingClientRect();
    canvas.width = rect.width;
    canvas.height = rect.height;
});