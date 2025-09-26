function goToPage({ page, max, currentPage, baseUrl, onNavigate, onInvalid }) {
    if (!isNaN(page) && page > 0 && page <= max) {
        if (page !== currentPage && onNavigate) {
            const url = baseUrl
                ? new URL(baseUrl, window.location.href)
                : new URL(window.location.href);

            const activeTab = url.searchParams.get('activeTab') || 'renovations';
            const pageParam = activeTab === 'users' ? 'userPage' : 'recordPage';

            url.searchParams.set(pageParam, String(page));

            onNavigate(url.toString());
        }
    } else if (!isNaN(page) && (page <= 0 || page > max)) {
        if (onInvalid) {
            onInvalid(
                `The page number is outside the range of available pages. Please enter a page between 1 and ${max}.`
            );
        }
    }
}

export { goToPage };
