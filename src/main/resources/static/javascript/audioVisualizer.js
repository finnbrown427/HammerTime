    function startVisualizer() {
    navigator.mediaDevices.getUserMedia({ audio: true }).then(stream => {
        // Initialize the mute state
        window.isMuted = false;
        // Get the microphone input
        // ChatGPT helped to create this for the audio visualizer
        const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
        const source = audioCtx.createMediaStreamSource(stream);
        const analyser = audioCtx.createAnalyser();
        analyser.fftSize = 64;

        const bufferLength = analyser.frequencyBinCount;
        const dataArray = new Uint8Array(bufferLength);

        source.connect(analyser);

        const canvas = document.getElementById('audioCanvas');
        const canvasCtx = canvas.getContext('2d');

        function draw() {
            // Function to draw the audio box
            requestAnimationFrame(draw);
            analyser.getByteFrequencyData(dataArray);

            const width = canvas.width;
            const height = canvas.height;
            // Turns audio bars off if muted
            if (window.isMuted){
                canvasCtx.clearRect(0,0, width, height);
                return;
            }

            canvasCtx.clearRect(0, 0, width, height);

            // Drawing the bars in the audio box
            const barCount = bufferLength;
            const barWidth = 3;
            const gap = 1;
            const totalWidth = barCount * (barWidth + gap) - gap;
            const offsetX = (width - totalWidth) / 2;

            for (let i = 0; i < barCount; i++) {
                const value = dataArray[i];
                const barHeight = (value / 255) * height;
                const x = offsetX + i * (barWidth + gap);
                const y = height - barHeight;

                // Colour logic
                if (value < 85) {
                    canvasCtx.fillStyle = 'limegreen';
                } else if (value < 170) {
                    canvasCtx.fillStyle = 'yellow';
                } else {
                    canvasCtx.fillStyle = 'red';
                }

                canvasCtx.fillRect(x, y, barWidth, barHeight);
            }
        }

        draw();
    }).catch(err => {
        console.warn("Mic access denied or not available.");
    });
}

    window.addEventListener("DOMContentLoaded", startVisualizer);


    if (typeof module !== 'undefined') {
        module.exports = { startVisualizer };
    }