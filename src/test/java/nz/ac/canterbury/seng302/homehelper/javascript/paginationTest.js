/**
 * @jest-environment jsdom
 */


function createTestPage(totalPages, currentPage, baseUrl) {
    const prevPage = Math.max(currentPage - 1, 1);
    const nextPage = Math.min(currentPage + 1, totalPages);

    const startPage = Math.max(currentPage - 2, 1);
    const endPage = Math.min(currentPage + 2, totalPages);

    // Generate page links for small screens
    const smallScreenPage = `
        <li class="page-item d-inline-block d-sm-none active">
            <a class="page-link" href="${baseUrl}${currentPage}">${currentPage}</a>
        </li>
    `;

    // Generate page links for larger screens
    const pageLinks = [];
    for (let i = startPage; i <= endPage; i++) {
        const activeClass = i === currentPage ? ' active' : '';
        pageLinks.push(`
            <li id="current-page-button-parent" class="page-item d-none d-sm-inline-block${activeClass}">
                <a  id="current-page-button" class="page-link" href="${baseUrl}${i}">${i}</a>
            </li>
        `);
    }

    // Generate "First" and "Last" links
    const firstLink = `
        <li id="first-button-parent" class="page-item ${(currentPage === 1|| totalPages < 10) ? 'disabled' : ''}">
            <a id="first-button" class="page-link" href="${baseUrl}1">First</a>
        </li>`;

    const lastLink = `
        <li id="last-button-parent" class="page-item ${(currentPage === totalPages || totalPages < 10)? 'disabled' : ''}">
            <a id="last-button" class="page-link" href="${baseUrl}${totalPages}">Last</a>
        </li>`;

    // Generate Prev and Next links
    const prevLink = `
        <li id="prev-parent" class="page-item ${currentPage === 1 ? 'disabled' : ''}">
            <a id="prev-button" class="page-link" href="${baseUrl}${prevPage}">Prev</a>
        </li>`;

    const nextLink = `
        <li id="next-parent" class="page-item ${currentPage === totalPages ? 'disabled' : ''}">
            <a id="next-button" class="page-link" href="${baseUrl}${nextPage}">Next</a>
        </li>`;

    return `
<div>
    <nav>
        <ul class="pagination">
            ${firstLink}
            ${prevLink}
            ${smallScreenPage}
            ${pageLinks.join('')}
            ${nextLink}
            ${lastLink}
        </ul>
    </nav>
</div>
    `;
}

describe('U7006-AC8,9,10: Pagination Buttons', () => {
    const baseURL = 'baseURL'

    beforeEach(() => {
        document.body.innerHTML = '';
    })

    test('next button exists on the last page and is disabled', () => {
        document.body.innerHTML  = createTestPage(20, 20, baseURL);
        const nextButton = document.getElementById('next-button');
        expect(nextButton).not.toBeNull();
        const nextParent = document.getElementById('next-parent');
        expect(nextParent.classList.contains('disabled')).toBe(true);
        expect(nextButton.textContent).toBe('Next');
        const expectedHref = `${baseURL}${20}`; // since currentPage=20, nextPage=20
        expect(nextButton.getAttribute('href')).toContain(expectedHref);
    });

    test('prev button exists on page 1 and is disabled', () => {
        document.body.innerHTML  = createTestPage(20, 1, baseURL);
        const prevButton = document.getElementById('prev-button');
        expect(prevButton).not.toBeNull();
        const prevParent = document.getElementById('prev-parent');
        expect(prevButton.textContent).toBe('Prev');
        expect(prevParent.className === 'page-item disabled').toBe(true);
        const expectedHref = `${baseURL}${1}`; // since currentPage=1, prevPage=1
        expect(prevButton.getAttribute('href')).toContain(expectedHref);
    });

    test('last button exists on page 1 and links to last page first button is disabled', () => {
        document.body.innerHTML  = createTestPage(20, 1, baseURL);
        const lastButton = document.getElementById('last-button');
        expect(lastButton).not.toBeNull();
        expect(lastButton.textContent).toBe('Last');
        const expectedHref = `${baseURL}${20}`; // since total pages = 20
        expect(lastButton.getAttribute('href')).toContain(expectedHref);
        const firstButton = document.getElementById('first-button');
        expect(firstButton).not.toBeNull();
        expect(firstButton.textContent).toBe('First');
        const firstButtonParent = document.getElementById('first-button-parent');
        expect(firstButtonParent.className === 'page-item disabled').toBe(true);
    });

    test('last and first buttons are disabled for less than 10 total pages', () => {
        document.body.innerHTML  = createTestPage(9, 1, baseURL);
        const lastButton = document.getElementById('last-button');
        expect(lastButton).not.toBeNull();
        expect(lastButton.textContent).toBe('Last');
        const firstButton = document.getElementById('first-button');
        expect(firstButton).not.toBeNull();
        expect(firstButton.textContent).toBe('First');
        const lastButtonParent = document.getElementById('last-button-parent');
        expect(lastButtonParent.className === 'page-item disabled').toBe(true);
        const firstButtonParent = document.getElementById('last-button-parent');
        expect(firstButtonParent.className === 'page-item disabled').toBe(true);
    });
})