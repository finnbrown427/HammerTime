window.displayDonationOverlay = function (amount, username, message) {
    const canvas = document.getElementById('donationCanvas')
    const canvasCtx = canvas.getContext('2d')

    function draw() {
        requestAnimationFrame(draw)
        canvasCtx.clearRect(0, 0, canvas.width, canvas.height)

        canvasCtx.fillRect(0, 0, 100, 100)

    }

    draw()

}
