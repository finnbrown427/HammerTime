/**
 * @jest-environment jsdom
 */

const { validate_message } = require('../../../../../../../../main/resources/static/javascript/livechat.js');

describe('validate_message', () => {
    let input, errorText;

    beforeEach(() => {
        // Create fake DOM elements for testing
        input = document.createElement('textarea');
        errorText = document.createElement('div');
        errorText.classList.add('invalid-feedback');
        document.body.appendChild(input);
        document.body.appendChild(errorText);
    });

    afterEach(() => {
        document.body.innerHTML = '';
        jest.clearAllMocks()
    });

    test('marks input as invalid when message is empty', () => {
        input.value = '   ';
        validate_message(input, errorText);
        expect(input.classList.contains('is-invalid')).toBe(true);
        expect(errorText.textContent).toBe('Message cannot be empty');
    });

    test('marks input as invalid when message is too long', () => {
        input.value = 'a'.repeat(301);
        validate_message(input, errorText);
        expect(input.classList.contains('is-invalid')).toBe(true);
        expect(errorText.textContent).toBe('Message must not exceed 300 characters');
    });

    test('clears error when message is valid', () => {
        input.value = 'Valid message';
        validate_message(input, errorText);
        expect(input.classList.contains('is-invalid')).toBe(false);
        expect(errorText.textContent).toBe('');
        expect(errorText.style.display).toBe('none');
    });
});
