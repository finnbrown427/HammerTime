document.addEventListener('DOMContentLoaded', () => {
    const container = document.getElementById('chatMessagesContainer');
    if (container) {
        container.scrollTop = container.scrollHeight;
    }

    const chatButton = document.getElementById('chat-tab');
    const mobileContainer = document.getElementById('mobileChatMessagesContainer');
    chatButton.addEventListener('click', () => {
        mobileContainer.scrollTop = mobileContainer.scrollHeight;
    })

});

window.addEventListener('resize', () => {
    const tabButton = document.getElementById('info-tab');
    const width = window.innerWidth;

    if (width > 992) {
        tabButton.click();
    }
});


