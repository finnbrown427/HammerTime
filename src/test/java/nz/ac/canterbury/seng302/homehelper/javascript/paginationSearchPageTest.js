/**
 * @jest-environment jsdom
 */

let { onResizeDebounced, getActiveTab, updatePageSize } =
(typeof window !== 'undefined' && window.__resizePagingTestHooks) || {};

if (!onResizeDebounced || !getActiveTab || !updatePageSize) {
    require('../../../../../../../../main/resources/static/javascript/paginationSearchPage');
    ({ onResizeDebounced, getActiveTab, updatePageSize } = window.__resizePagingTestHooks);
}

function createRenovationsPageInfo(currentPage = 1, totalElements = 42) {
    document.body.innerHTML = `
      <div id="recordsPageInfo" data-current-page="${currentPage}" data-total-elements="${totalElements}"></div>
      <div id="displayTabs">
        <a id="users-tab" class="nav-link"></a>
        <a id="renovations-tab" class="nav-link active"></a>
      </div>
    `;
}

function createUsersPageInfo(currentPage = 1, totalElements = 100) {
    document.body.innerHTML = `
      <div id="usersPageInfo" data-current-page="${currentPage}" data-total-elements="${totalElements}"></div>
      <div id="displayTabs">
        <a id="users-tab" class="nav-link active"></a>
        <a id="renovations-tab" class="nav-link"></a>
      </div>
    `;
}

describe('Pagination & Page Size Tests', () => {
    beforeEach(() => {
        global.baseCount = 12;
        global.mediumWindowCount = 8;
        global.smallWindowCount = 4;

        window.history.replaceState({}, '', '/search?recordPageSize=5&recordPage=2');

        Object.defineProperty(window, 'innerWidth', { value: 1200, writable: true });

        delete window.location;
        window.location = new URL('http://localhost/search?recordPageSize=5&recordPage=2');
        window.location.replace = jest.fn();
    });

    afterEach(() => {
        document.body.innerHTML = '';
    });

    test('getActiveTab falls back to DOM if no URL param', () => {
        createRenovationsPageInfo();
        expect(getActiveTab()).toBe('renovations');

        document.querySelector('#renovations-tab').classList.remove('active');
        document.querySelector('#users-tab').classList.add('active');
        expect(getActiveTab()).toBe('users');
    });

    test('onResizeDebounced waits before firing callback', () => {
        jest.useFakeTimers();
        const fn = jest.fn();
        const debounced = onResizeDebounced(fn);

        debounced();
        debounced();
        expect(fn).not.toHaveBeenCalled();

        jest.advanceTimersByTime(120);
        expect(fn).toHaveBeenCalledTimes(1);
    });
});
