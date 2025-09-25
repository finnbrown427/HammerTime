(function () {
    let t;
    function onResizeDebounced(fn) {
        return function () {
            clearTimeout(t);
            t = setTimeout(fn, 120);
        };
    }

    function getActiveTab() {
        const url = new URL(window.location.href);
        const fromUrl = url.searchParams.get("activeTab");
        if (fromUrl === "users" || fromUrl === "renovations") return fromUrl;

        const activeBtn = document.querySelector('#displayTabs .nav-link.active');
        if (activeBtn && activeBtn.id === 'users-tab') return 'users';
        return 'renovations';
    }

    function updatePageSize() {
        const url = new URL(window.location.href);
        const width = window.innerWidth;

        if (
            typeof baseCount === 'undefined' ||
            typeof mediumWindowCount === 'undefined' ||
            typeof smallWindowCount === 'undefined'
        ) {
            console.error('Page size configuration variables not defined');
            return;
        }

        const activeTab = getActiveTab();
        const isUsers = activeTab === 'users';
        const pageParam     = isUsers ? 'userPage'      : 'recordPage';
        const pageSizeParam = isUsers ? 'userPageSize'  : 'recordPageSize';
        const pageInfoId    = isUsers ? 'usersPageInfo' : 'recordsPageInfo';

        let newPageSize = baseCount;
        if (width < 990 && width >= 750) newPageSize = mediumWindowCount;
        else if (width < 750) newPageSize = smallWindowCount;

        const currentSizeRaw = url.searchParams.get(pageSizeParam);
        const currentPageSize = currentSizeRaw ? parseInt(currentSizeRaw, 10) : NaN;

        const pageInfo = document.getElementById(pageInfoId);
        if (!pageInfo) return;

        const currentPage = Number(pageInfo.dataset.currentPage || 1);
        const totalElements = Number(pageInfo.dataset.totalElements || 0);

        if (!Number.isNaN(currentPageSize) && currentPageSize === newPageSize) return;

        const computedTotalPages = Math.max(1, Math.ceil(totalElements / (newPageSize || 1)));
        url.searchParams.set(pageSizeParam, String(newPageSize));

        const newPage = Math.min(currentPage, computedTotalPages);
        url.searchParams.set(pageParam, String(newPage));
        url.searchParams.set('activeTab', activeTab);

        if (url.toString() !== window.location.href) {
            window.location.replace(url.toString());
        }
    }

    window.addEventListener('load', updatePageSize);
    window.addEventListener('resize', onResizeDebounced(updatePageSize));

    window.__resizePagingTestHooks = {
        onResizeDebounced,
        getActiveTab,
        updatePageSize
    };
})();
