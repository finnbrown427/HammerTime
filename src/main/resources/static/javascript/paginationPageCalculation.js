function updatePageSize() {
    const url = new URL(window.location.href);
    const width = window.innerWidth;

    if (typeof baseCount === 'undefined' || typeof smallWindowCount === 'undefined') {
        console.error('Configuration variables not defined');
        return;
    }

    let newPageSize = baseCount;
    if (width < 990 && width >= 750) {
        newPageSize = mediumWindowCount;
    } else if (width < 750) {
        newPageSize = smallWindowCount;
    }

    const currentPageSize = parseInt(url.searchParams.get("pageSize"), 10);

    const pageInfo = document.getElementById('pageInfo');
    const currentPage = Number(pageInfo.dataset.currentPage);
    const totalElements = Number(pageInfo.dataset.totalElements);

    const totalPages = Math.ceil(totalElements / newPageSize);

    if (currentPageSize !== newPageSize) {
        url.searchParams.set("pageSize", newPageSize);
        if (currentPage > totalPages) {
            url.searchParams.set("page", totalPages);
        }
        window.location.href = url.toString(); // triggers page refresh
    }
}

window.addEventListener('load', updatePageSize);
window.addEventListener('resize', updatePageSize);

