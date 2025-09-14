function connectWebSocket() {
    console.log('attempting to connect to websocket: ');


    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}${websocketPath}`;


    websocket = new WebSocket(wsUrl);

    websocket.onopen = function() {
        console.log('Chat connected to WebSocket');
    }
}

document.addEventListener('DOMContentLoaded', () => {
    connectWebSocket()

    const container = document.getElementById('chatMessagesContainer');
    if (container) {
        container.scrollTop = container.scrollHeight;
    }

    const chatButton = document.getElementById('chat-tab');
    const mobileContainer = document.getElementById('mobileChatMessagesContainer');
    chatButton.addEventListener('click', () => {
        mobileContainer.scrollTop = mobileContainer.scrollHeight;
    })

    const sendButton = document.getElementById('sendMessageBtn');
    if (sendButton) {
        sendButton.addEventListener('click', () => {
            var messageInput = document.getElementById('chatMessageInput');
            console.log('Message getting sendy: ' + messageInput.value);
            messageInput.value = '';
        });
    }
});

window.addEventListener('resize', () => {
    const tabButton = document.getElementById('info-tab');
    const width = window.innerWidth;

    if (width > 992) {
        tabButton.click();
    }
});




// // Connect to WebSocket server
// function connectWebSocket() {
//     const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
//     const wsUrl = `${protocol}//${window.location.host}${websocketPath}`;
//
//     websocket = new WebSocket(wsUrl);
//
//     websocket.onopen = function() {
//         console.log('WebSocket connected');
//         // join the stream
//         if (!isMockData) {
//             console.log('Sending join-stream message for stream:', currentStreamId)
//             sendMessage({
//                 type: 'join-stream',
//                 streamId: currentStreamId
//             });
//         } else {
//             sendMessage({
//                 type: 'join-mock-stream',
//                 streamId: currentStreamId
//             });
//         }
//
//     };
//
//     websocket.onmessage = function(event) {
//         console.log('WebSocket message Incoming:', event.data);
//         const message = JSON.parse(event.data);
//         handleWebSocketMessageViewer(message);
//     };
//
//     websocket.onclose = function() {
//         console.log('WebSocket disconnected');
//
//
//         // Attempt to reconnect after a short delay
//         setTimeout(() => {
//             console.log('Attempting to reconnect WebSocket...');
//             connectWebSocket();
//         }, 2000);
//     };
//
//     websocket.onerror = function(error) {
//         console.error('WebSocket error:', error);
//     };
// }



