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
    const firstLink = totalPages > 10 ? `
        <li class="page-item ${currentPage === 1 ? 'disabled' : ''}">
            <a class="page-link" href="${baseUrl}1">First</a>
        </li>` : '';

    const lastLink = totalPages > 10 ? `
        <li class="page-item ${currentPage === totalPages ? 'disabled' : ''}">
            <a id="last-button" class="page-link" href="${baseUrl}${totalPages}">Last</a>
        </li>` : '';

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

describe('U7006-AC8: Previous and Next buttons are visible', () => {
    const baseURL = 'baseURL'
    function navigate(url) {
        sessionStorage.setItem('scrollPosition', window.scrollY);
        window.location.href = url;
    }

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

    // test('current page number is highlighted and navigating next highlights the next number', () => {
    //     document.body.innerHTML  = createTestPage(20, 1, baseURL);
    //     const nextButton = document.getElementById('next-button');
    //     expect(nextButton).not.toBeNull();
    //     // document.getElementById('next-button')
    //     //     .addEventListener('click', () => {
    //     //     goToPage({ page: 2, max: 20, currentPage: 1, baseUrl, onNavigate: navigate, onInvalid: showError });
    //     // });
    //
    //     let currentPageButton = document.getElementById('current-page-button');
    //     expect(currentPageButton.textContent).toBe("1");
    //     const currentPageButtonParent = document.getElementById('current-page-button-parent');
    //     expect(currentPageButtonParent).not.toBeNull();
    //     expect(currentPageButtonParent.classList.contains('active')).toBe(true);
    //     nextButton.click();
    //     currentPageButton = document.getElementById('current-page-button');
    //     expect(currentPageButton.textContent).toBe("2");
    //     }
    // );
})