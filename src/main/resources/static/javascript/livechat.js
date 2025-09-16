
function initializeChat() {
    // Use the existing websocket from viewer.js
    if (!websocket || websocket.readyState !== WebSocket.OPEN) {
        console.error('WebSocket not connected or not available');
        setTimeout(initializeChat, 1000);
        return;
    }

    console.log('Chat connected to existing WebSocket');
}

function sendChatMessage(message) {
    if (websocket && websocket.readyState === WebSocket.OPEN) {
        websocket.send(JSON.stringify(message));
    } else {
        console.error('WebSocket not connected');
    }
}

// from chatGPT to fix path joining issues
function joinPaths(base, path) {
    if (!base) return path;
    if (!path) return base;

    if (base.endsWith('/') && path.startsWith('/')) {
        return base + path.substring(1);
    } else if (!base.endsWith('/') && !path.startsWith('/')) {
        return base + '/' + path;
    }

    return base + path;
}

function displayChatMessage(currentUserUsername, message, timestamp, profilePicture) {
    const container = document.getElementById('chatMessagesContainer');
    const mobileContainer = document.getElementById('mobileChatMessagesContainer');

    if (!container || !mobileContainer) {
        console.error('Chat containers not found');
        return;
    }

    // Create message with the correct HTML structure matching the template
    const messageElement = document.createElement('div');
    messageElement.className = 'chat-message';

    messageElement.innerHTML = `
        <div class="chat-bubble w-100">
            <div class="chat-header">
                <div class="chat-user">
                    <img class="chat-avatar" src="${joinPaths(contextPath, profilePicture)}" alt="images/eye-fill.svg"/>
                    <span class="chat-username">${currentUserUsername}</span>
                </div>
                <span class="chat-time">${timestamp}</span>
            </div>
            <div class="chat-content">${message}</div>
        </div>
    `;

    document.getElementById('chatMessages').appendChild(messageElement);

    const mobileMessageElement = messageElement.cloneNode(true);
    document.getElementById('mobileChatMessages').appendChild(mobileMessageElement);

    // Auto-scroll to bottom
    container.scrollTop = container.scrollHeight;
    mobileContainer.scrollTop = mobileContainer.scrollHeight;
}

document.addEventListener('DOMContentLoaded', () => {
    // Wait a moment for viewer.js to establish the WebSocket connection
    setTimeout(initializeChat, 500);

    const container = document.getElementById('chatMessagesContainer');
    if (container) {
        container.scrollTop = container.scrollHeight;
    }

    const chatButton = document.getElementById('chat-tab');
    if (chatButton) {
        const mobileContainer = document.getElementById('mobileChatMessagesContainer');
        chatButton.addEventListener('click', () => {
            mobileContainer.scrollTop = mobileContainer.scrollHeight;
        });
    }

    // Desktop send button
    const sendButton = document.getElementById('sendMessageBtn');
    if (sendButton) {
        sendButton.addEventListener('click', sendChat);
    }

    // Mobile send button
    const mobileSendButton = document.getElementById('mobileSendMessageBtn');
    if (mobileSendButton) {
        mobileSendButton.addEventListener('click', sendChatMobile);
    }

    // Add keypress event listeners for Enter key
    const chatInput = document.getElementById('chatMessageInput');
    if (chatInput) {
        chatInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendChat();
            }
        });
    }

    const mobileChatInput = document.getElementById('mobileChatMessageInput');
    if (mobileChatInput) {
        mobileChatInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendChatMobile();
            }
        });
    }
});

function sendChat() {
    const messageInput = document.getElementById('chatMessageInput');
    const message = messageInput.value.trim();

    if (message && websocket && currentStreamId) {
        const now = new Date();
        const timestamp = now.getHours().toString().padStart(2, '0') + ':' +
                         now.getMinutes().toString().padStart(2, '0');

        sendChatMessage({
            type: 'send-chat',
            streamId: currentStreamId,
            message: message,
            profilePicture: currentProfilePic,
            username: currentUserUsername
        });

        displayChatMessage(currentUserUsername, message, timestamp, currentProfilePic);

        console.log('Message sent: ' + message);
        messageInput.value = '';
    }
}

function sendChatMobile() {
    const messageInput = document.getElementById('mobileChatMessageInput');
    const message = messageInput.value.trim();

    if (message && websocket && currentStreamId) {
        const now = new Date();
        const timestamp = now.getHours().toString().padStart(2, '0') + ':' +
                         now.getMinutes().toString().padStart(2, '0');

        sendChatMessage({
            type: 'send-chat',
            streamId: currentStreamId,
            message: message,
            profilePicture: currentProfilePic,
            username: currentUserUsername
        });

        displayChatMessage(currentUserUsername, message, timestamp, currentProfilePic);

        console.log('Message sent: ' + message);
        messageInput.value = '';
    }
}

window.addEventListener('resize', () => {
    const tabButton = document.getElementById('info-tab');
    const width = window.innerWidth;

    if (width > 992 && tabButton) {
        tabButton.click();
    }
});

// Make the function accessible to viewer.js
window.displayChatMessage = displayChatMessage;