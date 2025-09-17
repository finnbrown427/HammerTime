window.displayDonationOverlay = function (amount, username, message) {
    const canvas = document.getElementById('donationCanvas');
    canvas.style.display = 'block'
    const canvasCtx = canvas.getContext('2d');
    const livestream = document.getElementById('livestreamBox');
    const livestreamRect = livestream.getBoundingClientRect()
    const width = livestreamRect.width;
    const height = livestreamRect.height;

    canvas.width = width
    canvas.height = height

    let startTime = null;
    let animationFrameId;

    const maxMessageLength = (width >= 768) ? 50 : 40;

    function formatMessage(message, maxLineLength) {
        const lines = [];

        for (let i = 0; i < message.length; i += maxLineLength) {
            lines.push(message.substring(i, i + maxLineLength));
        }
        return lines;
    }

    function formatUsername() {
        const lines = [];
        if (username.length >= 10) {
            lines.push(username)
            lines.push(`donated $${amount}`)
        } else {
            lines.push(`${username} donated $${amount}`)
        }
        return lines;
    }

    const confettiCount = 60;
    const confettiParticles = [];

    function createConfettiParticles() {
        for (let i = 0; i < confettiCount; i++) {
            const randomImage = confettiImages[Math.floor(Math.random() * confettiImages.length)];

            confettiParticles.push({
                x: Math.random() * width,
                y: Math.random() * -height, // start above canvas
                size: 20 + Math.random() * 20,
                speed: 1 + Math.random() * 3,
                rotation: Math.random() * 2 * Math.PI,
                rotationSpeed: (Math.random() - 0.5) * 0.1,
                image: randomImage
            });
        }
    }


    createConfettiParticles();


    function draw(timestamp) {
        if (!startTime) startTime = timestamp;
        const elapsed = timestamp - startTime;

        canvasCtx.clearRect(0, 0, width, height);

        // Semi-transparent background
        canvasCtx.globalAlpha = 0.5;
        canvasCtx.fillStyle = 'black';
        canvasCtx.fillRect(0, 0, width, height);

        // Font sizes and line height
        const donationFontSize = (width >= 768) ? 30 : 20;
        const messageFontSize = (width >= 768) ? 20 : 14;
        const lineHeight =  (width >= 768) ? 25 : 15;
        const topPadding = 20; // padding from top if pushed up

        const lines = formatMessage(message, maxMessageLength);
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

        let usernameLines = formatUsername()
        usernameLines.forEach( line =>{
            canvasCtx.fillText(line, width / 2, startY);
            startY += lineHeight
        })

        canvasCtx.font = `${messageFontSize}px Arial`;
        let messageY = startY + donationFontSize / 2 + 5;

        lines.forEach(line => {
            canvasCtx.fillText(line, width / 2, messageY);
            messageY += lineHeight;
        });


        // Draw confetti
        confettiParticles.forEach(particle => {
            particle.y += particle.speed;
            particle.rotation += particle.rotationSpeed;

            // If it falls below screen, reset to top
            if (particle.y > height + particle.size) {
                particle.y = -particle.size;
                particle.x = Math.random() * width;
            }

            canvasCtx.save();
            canvasCtx.translate(particle.x, particle.y);
            canvasCtx.rotate(particle.rotation);
            canvasCtx.drawImage(particle.image, -particle.size / 2, -particle.size / 2, particle.size, particle.size);
            canvasCtx.restore();
        });


        if (elapsed < Math.max(5000, lines.length * 1000)) {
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