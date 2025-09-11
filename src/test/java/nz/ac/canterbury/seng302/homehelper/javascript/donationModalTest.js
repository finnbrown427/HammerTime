/**
 * @jest-environment jsdom
 */

function createTestStreamPage() {
    document.body.innerHTML = `
    <button id="donate-button">Donate</button>
    <div class="modal fade" id="donations-modal">
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        <button id="submit-donation" class="btn mb-2 w-25 submission-button">Send</button>
    </div>
    <div class="modal fade" id="confirm-donations-modal" tabindex="-1" aria-hidden="true">
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        <button id="submit-donation-confirmation" class="btn mb-2 w-25 submission-button">Confirm</button>
        <button id="cancel-donation" class="btn mb-2 w-25 secondary-button">Cancel</button>
    </div>        
    `;
}

describe('Donation Modal opens and closes test', () => {

    beforeEach(() => {
        document.body.innerHTML = ``;
    });
    afterEach(() => {
        // Clean up after each test
        document.body.innerHTML = '';
    });

    test('when the donation button is pushed, the modal opens', () => {
        createTestStreamPage();
        const donateButton = document.getElementById('donate-button');
        donateButton.click();
        const modal = document.getElementById('donations-modal');

        })

    });


