/**
 * @jest-environment jsdom
 */

const { initializeTopUpForm } = require('../../../../../../../../main/resources/static/javascript/topUpWallet.js');

// mocking Stripe with VISA test card
global.Stripe = jest.fn(() => ({
    elements: jest.fn(() => ({
        create: jest.fn(() => ({
            mount: jest.fn(),
            on: jest.fn(),
            _complete: false,
            _value: '4242424242424242'
        }))
    }))
}));

// Mock bootstrap for modal
global.bootstrap = {
    Modal: jest.fn(() => ({
        show: jest.fn(),
        hide: jest.fn()
    })),
    Modal: {
        getInstance: jest.fn(() => ({
            hide: jest.fn()
        }))
    }
};

function setupTopUpForm() {
    document.body.innerHTML = `
        <div class="container">
            <form id="payment-form">
                <div class="input-group">
                    <span class="input-group-text">$</span>
                    <input id="top-up-amount" name="top-up-amount" type="number" class="form-control">
                </div>
                
                <div id="card-number" class="form-control"></div>
                <div id="card-number-error" class="text-danger"></div>
                
                <input id="card-holder-name" name="card-holder-name" class="form-control">
                <div id="card-name-error" class="text-danger"></div>
                
                <div id="card-expiry-date" class="form-control"></div>
                <div id="card-expiry-error" class="text-danger"></div>
                
                <div id="card-cvc" class="form-control"></div>
                <div id="card-cvc-error" class="text-danger"></div>
                
                <button type="submit" id="submit-button" class="btn">Submit</button>
            </form>
            
            <div class="modal fade" id="top-up-confirmation-modal">
                <div class="modal-dialog">
                    <div class="modal-content">
                        <div class="modal-body">
                            <p>Top-Up Amount: <span id="confirm-amount"></span></p>
                            <p>Card: <span id="confirm-card-number"></span></p>
                            <p>Cardholder Name: <span id="confirm-card-name"></span></p>
                        </div>
                        <div class="modal-footer">
                            <button id="confirm-pay-btn" class="btn">Yes</button>
                        </div>
                    </div>
                </div>
            </div>
            
            <div id="loading-overlay" class="d-none"></div>
        </div>
    `;
}

describe('Top-Up Form Validation', () => {
    beforeEach(() => {
        setupTopUpForm();
        fetch = jest.fn().mockImplementation(() =>
            Promise.resolve({
                ok: true,
                json: () => Promise.resolve({clientSecret: 'secret'})
            })
        );
    });

    afterEach(() => {
        document.body.innerHTML = '';
        jest.clearAllMocks();
    })

    test.each([
        ['1000000000000', false],
        ['     ', false],
        ['-10', false],
        ['100.50', false],
        ['67', true],
        ['0', false],
        ['4', false],
        ['', false],
        [null, false],
        ['2e', false],
        ['100.0', true],
        ['5', true],
        ['1000', true],
        ['1001', false]
    ])('should validate top up amount "%s" as %s', (inputValue, expected) => {
        const topUp = initializeTopUpForm('pk_test_key', '/', 'token', 'X-CSRF-TOKEN');
        const amountInput = document.getElementById('top-up-amount');
        amountInput.value = inputValue;
        const result = topUp.validateAmount(amountInput.value);
        expect(result).toBe(expected);

        if (expected) {
            expect(amountInput.classList.contains('is-invalid')).toBe(false);
        } else {
            expect(amountInput.classList.contains('is-invalid')).toBe(true);
        }
    });

    test.each([
        ['', false, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes'],
        ['   ', false, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes'],
        ['123', false, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes'],
        ['John@Doe', false, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes'],
        ['ALEX!!!!', false, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes'],
        ['😀', false, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes'],
        ['hiddenin😀letters', false, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes'],
        [Array(130).fill('a').join(''), false, 'Name must be 128 characters or less'],
        ['John', true, ''],
        ['Anne-Marie', true, ''],
        ["O'Connor", true, ''],
        ['Mock Tuah', true, ''],
        ['Šṕēćīąļ ƈḧąŕąćŧēŕś', true, '']
    ])('should validate cardholder name "%s" as %s', (inputValue, expected, expectedError) => {
        const topUp = initializeTopUpForm('pk_test_key', '/', 'token', 'X-CSRF-TOKEN');
        const nameInput = document.getElementById('card-holder-name');
        const nameError = document.getElementById('card-name-error');
        nameInput.value = inputValue;

        const result = topUp.validateName();
        expect(result).toBe(expected);
        expect(nameError.textContent).toBe(expectedError);
    });

})