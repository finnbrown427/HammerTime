let currentWebSocket = null;
const emptyChatErrorMessage = "Message cannot be empty"
const longChatErrorMessage = "Message must not exceed 300 characters"
let chatMessageIsErrored = false

function initializeChat() {
    currentWebSocket = window.streamWebSocket

    if (!currentWebSocket || currentWebSocket.readyState !== WebSocket.OPEN) {
        setTimeout(initializeChat, 1000);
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

function safeImageSrc(url, contextPath) {
    try {
        if (!url) return joinPaths(contextPath, "/images/default-avatar.png");
        const u = new URL(joinPaths(contextPath || "", url), window.location.origin);
        if (u.protocol === "http:" || u.protocol === "https:") {
            return u.pathname.startsWith("/") ? u.href : "/" + u.href; // normalized
        }
    } catch (e) { /* fall through */ }
    return joinPaths(contextPath, "/images/default-avatar.png");
}

function textToFragment(text) {
    const frag = document.createDocumentFragment();
    const parts = String(text).split(/\n/);
    parts.forEach((part, i) => {
        frag.appendChild(document.createTextNode(part));
        if (i < parts.length - 1) frag.appendChild(document.createElement('br'));
    });
    return frag;
}

function displayChatMessage(username, message, timestamp, profilePicture, donation) {
    const container = document.getElementById('chatMessagesContainer');
    const mobileContainer = document.getElementById('mobileChatMessagesContainer');
    if (!container || !mobileContainer) return;

    const messageDate = new Date(timestamp);
    const now = new Date();
    const sameDay = messageDate.toDateString() === now.toDateString();
    const formattedTime = sameDay
        ? messageDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        : messageDate.toLocaleDateString() + ' ' + messageDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

    const messageElement = document.createElement('div');
    messageElement.className = 'chat-message';

    const bubble = document.createElement('div');
    bubble.className = 'chat-bubble w-100' + (donation ? ' donation-message' : '');
    messageElement.appendChild(bubble);

    const header = document.createElement('div');
    header.className = 'chat-header';
    bubble.appendChild(header);

    const userWrap = document.createElement('div');
    userWrap.className = 'chat-user';
    header.appendChild(userWrap);

    const avatar = document.createElement('img');
    avatar.className = 'chat-avatar';
    avatar.alt = 'user avatar';
    avatar.src = safeImageSrc(profilePicture, contextPath);
    avatar.referrerPolicy = 'no-referrer'; // belt-and-braces
    userWrap.appendChild(avatar);

    const nameSpan = document.createElement('span');
    nameSpan.className = 'chat-username';
    nameSpan.textContent = String(username || 'Unknown'); // safe
    userWrap.appendChild(nameSpan);

    const timeSpan = document.createElement('span');
    timeSpan.className = 'chat-time';
    timeSpan.textContent = formattedTime;
    header.appendChild(timeSpan);

    const content = document.createElement('div');
    content.className = 'chat-content';

    content.appendChild(textToFragment(message == null ? '' : message));
    bubble.appendChild(content);

    document.getElementById('chatMessages').appendChild(messageElement);

    const mobileMessageElement = messageElement.cloneNode(true);
    document.getElementById('mobileChatMessages').appendChild(mobileMessageElement);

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

    const sendContainer = document.getElementById('chatSendMessageContainer');
    // Add keypress event listeners for Enter key
    attachSendChatListener(sendContainer)

    const mobileSendContainer = document.getElementById('mobileChatSendMessageContainer');
    attachSendChatListener(mobileSendContainer);
});

function attachSendChatListener(containerOrSelector) {
    const container = typeof containerOrSelector === 'string'
        ? document.querySelector(containerOrSelector)
        : containerOrSelector;
    if (!container) return;

    const input = container.querySelector('textarea');
    const button = container.querySelector('button');
    const errorText = container.querySelector('.invalid-feedback');

    if (input && button) {
        input.addEventListener('keypress', function(e) {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendChat(container);
            }
        });

        button.addEventListener('click', () => {sendChat(container)});

        input.addEventListener('input', () => {
            validate_message(input, errorText)
        });
    }
}

function sendChat(container) {
    const input = container.querySelector('textarea');
    const errorText = container.querySelector('.invalid-feedback');
    validate_message(input, errorText)
    if (!chatMessageIsErrored && currentWebSocket && currentStreamId) {
        fetch(sendChatMessageUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                'X-CSRF-TOKEN': csrf_token
            },
            body: new URLSearchParams({
                streamId: currentStreamId,
                message: input.value
            })
        })

        input.value = '';
        errorText.innerText = ''
        input.classList.remove('is-invalid')
    }

    input.style.height = 'auto';
}

function validate_message(inputField, errorText) {
    chatMessageIsErrored = false
    let trimmed_message = inputField.value.trim()
    if (trimmed_message.length <= 0) {
        chatMessageIsErrored = true
        errorText.textContent = emptyChatErrorMessage
    } else if (inputField.value.length > 300) {
        chatMessageIsErrored = true
        errorText.textContent = longChatErrorMessage
    }

    if (chatMessageIsErrored) {
        inputField.classList.add('is-invalid')
        errorText.style.display = 'block'
    } else {
        errorText.innerText = ''
        errorText.style.display = 'none'
        inputField.classList.remove('is-invalid')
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

if (typeof module !== 'undefined') {
    module.exports = {
        validate_message, displayChatMessage
    };
}