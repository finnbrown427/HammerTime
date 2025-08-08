/**
 * @jest-environment jsdom
 */

// Mock DOM elements before requiring the module - Fix from ChatGPT
document.body.innerHTML = `
  <input id="streetAddress" />
  <div id="suggestions"></div>
`;

global.window = window;
global.document = document;

window.AddressPageData = {
    locationSearchUrl: 'https://api.example.com/search?query='
}

const {
    selectSuggestion,
} = require('../../../../../../../../main/resources/static/javascript/addressLogic.js');

describe('U18 - AC14: Address Autofill Test', () => {
    beforeEach(() => {
        document.body.innerHTML = `
          <div>
            <input type="text" class="form-control" id="streetAddress" name="streetAddress" autocomplete="off">
            <div id="suggestions" class="dropdown-menu"></div>
            <input type="text" class="form-control" id="suburb" name="suburb">
            <input type="text" class="form-control" id="postcode" name="postcode">
            <input type="text" class="form-control" id="city" name="city">
            <input type="text" class="form-control" id="country" name="country">
          </div>
    `;

        jest.clearAllMocks();

        // Mock setTimeout and clearTimeout for debounce testing
        jest.useFakeTimers();

        // Mock fetch API
        global.fetch = jest.fn();

        // Setup globals used by addressLogic.js
        global.debounceTimeout = null;
        global.allowSuggestions = true;
        global.currentFocus = -1;
    });

    afterEach(() => {
        document.body.innerHTML = '';
        jest.restoreAllMocks();
        jest.useRealTimers();
    });

    test('suggestions container is initially hidden', () => {
        const suggestionsDiv = document.getElementById('suggestions');
        expect(suggestionsDiv.style.display).toBe('');
    });


    // test('showSuggestions renders only Geoapify link when no suggestions', () => {
    //     global.allowSuggestions = true;
    //     showSuggestions([]);
    //     const dropdown = document.getElementById('suggestions');
    //     expect(dropdown.innerHTML).not.toContain('No location suggestions are available.');
    // });

    test('selecting a suggestion fills in correct address fields', () => {
        const suggestion = {
            address: {
                address_line1: '123 Test St',
                suburb: 'Test Suburb',
                postcode: '12345',
                city: 'Test City',
                country: 'Test Country'
            }
        };

        selectSuggestion(suggestion);

        expect(document.getElementById('streetAddress').value).toBe('123 Test St');
        expect(document.getElementById('suburb').value).toBe('Test Suburb');
        expect(document.getElementById('postcode').value).toBe('12345');
        expect(document.getElementById('city').value).toBe('Test City');
        expect(document.getElementById('country').value).toBe('Test Country');
    });
});