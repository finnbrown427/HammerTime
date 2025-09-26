/**
 * @jest-environment jsdom
 */
global.streamId = "1";
const { displayChatMessage } = require('../../../../../../../../main/resources/static/javascript/livechat');

describe('displayChatMessage', () => {

    beforeAll(() => {
        global.contextPath = '';
    });

    beforeEach(() => {
        document.body.innerHTML = `
      <div id="chatMessagesContainer">
        <div id="chatMessages"></div>
      </div>
      <div id="mobileChatMessagesContainer">
        <div id="mobileChatMessages"></div>
      </div>
    `;
    });

    test('renders a donation message highlighted', () => {
        const username = 'jack';
        const message = 'jack donated $10!';
        const timestamp = new Date().toISOString();
        const profilePicture = '/images/add-profile-image.png';
        const donation = true;

        displayChatMessage(username, message, timestamp, profilePicture, donation);

        const chatMessage = document.querySelector('#chatMessages .chat-bubble');
        const mobileMessage = document.querySelector('#mobileChatMessages .chat-bubble');

        expect(chatMessage).not.toBeNull();
        expect(chatMessage.classList.contains('donation-message')).toBe(true);
        expect(chatMessage.querySelector('.chat-username').textContent).toBe('jack');
        expect(chatMessage.querySelector('.chat-content').textContent).toBe('jack donated $10!');

        expect(mobileMessage).not.toBeNull();
        expect(mobileMessage.classList.contains('donation-message')).toBe(true);
    });

    test('renders a normal message not highlighted', () => {
        const username = 'kai';
        const message = 'Hello everyone!';
        const timestamp = new Date().toISOString();
        const profilePicture = '/images/add-profile-image.png';
        const donation = false;

        displayChatMessage(username, message, timestamp, profilePicture, donation);

        const chatMessage = document.querySelector('#chatMessages .chat-bubble');
        expect(chatMessage.classList.contains('donation-message')).toBe(false);
    });
});
