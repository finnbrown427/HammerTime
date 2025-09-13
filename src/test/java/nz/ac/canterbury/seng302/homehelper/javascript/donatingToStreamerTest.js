/**
 * @jest-environment jsdom
 */

let amountInput, amountErrorMessage, messageInput, messageInputMessage;
const { validateDonationInput } = require('../../../../../../../../main/resources/static/javascript/donatingToStreamer.js');
const currentUserBalance = 100;
const profileLink = '/user/profile';

function createTestDonationModal() {
    document.body.innerHTML = `
    <input type="number" id="amount"/>
    <div id="amountErrorMessage"></div>
    
    <textarea id="message"></textarea>
    <div id="messageErrorMessage"></div>
  `;
    global.eyeImagePath = '/img/eye.svg';
}

describe('Test donation input validation', () => {
    beforeEach(() => {
        createTestDonationModal();

        amountInput = document.getElementById('amount');
        amountErrorMessage = document.getElementById('amountErrorMessage');
        messageInput = document.getElementById('message');
        messageInputMessage = document.getElementById('messageErrorMessage');
    });

    test('valid input passes validation', () => {
        const isErrored = validateDonationInput('50', 'Great stream!', currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink);
        expect(isErrored).toBe(false);
        expect(amountInput.classList.contains('is-invalid')).toBe(false);
        expect(amountErrorMessage.textContent).toBe('');
        expect(messageInput.classList.contains('is-invalid')).toBe(false);
        expect(messageInputMessage.textContent).toBe('');
    })

    test('amount below minimum fails validation', () => {
        const isErrored = validateDonationInput('3', 'Great stream!', currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink);
        expect(isErrored).toBe(true);
        expect(amountInput.classList.contains('is-invalid')).toBe(true);
        expect(amountErrorMessage.textContent).toBe('Please enter a whole number between $5 and $1000.');
    });

    test('amount above maximum fails validation', () => {
        const isErrored = validateDonationInput('1500', 'Great stream!', currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink);
        expect(isErrored).toBe(true);
        expect(amountInput.classList.contains('is-invalid')).toBe(true);
        expect(amountErrorMessage.textContent).toBe('Please enter a whole number between $5 and $1000.');
    });

    test('amount exceeding balance fails validation', () => {
        const isErrored = validateDonationInput('150', 'Great stream!', currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink);
        expect(isErrored).toBe(true);
        expect(amountInput.classList.contains('is-invalid')).toBe(true);
        expect(amountErrorMessage.innerHTML).toBe(`Insufficient funds. Please top up your account. <a href="${profileLink}">Click here to top up</a>.`);
    });

    test('non-integer amount fails validation', () => {
        const isErrored = validateDonationInput('20.5', 'Great stream!', currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink);
        expect(isErrored).toBe(true);
        expect(amountInput.classList.contains('is-invalid')).toBe(true);
        expect(amountErrorMessage.textContent).toBe('Please enter a whole number between $5 and $1000.');
    });

    test('empty amount fails validation', () => {
        const isErrored = validateDonationInput('', 'Great stream!', currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink);
        expect(isErrored).toBe(true);
        expect(amountInput.classList.contains('is-invalid')).toBe(true);
        expect(amountErrorMessage.textContent).toBe('Please enter a whole number between $5 and $1000.');
    });

    test('message exceeding 512 characters fails validation', () => {
        const longMessage = 'a'.repeat(513);
        const isErrored = validateDonationInput('50', longMessage, currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink);
        expect(isErrored).toBe(true);
        expect(messageInput.classList.contains('is-invalid')).toBe(true);
        expect(messageInputMessage.textContent).toBe('Please enter a message up to 512 characters long.');
    });
});