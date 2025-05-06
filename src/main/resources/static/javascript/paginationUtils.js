(function(root, factory) {
    if (typeof module === 'object' && module.exports) {
        // Node / Jest
        module.exports = factory();
    } else {
        // browser
        root.goToPage = factory();
    }
}(typeof window !== 'undefined' ? window : this, function() {

    function goToPage({ page, max, currentPage, baseUrl, onNavigate, onInvalid }) {
        if (!isNaN(page) && page > 0 && page <= max) {
            if (page !== currentPage && onNavigate) {
                const cleanBaseUrl = baseUrl
                    .replace(/[?&]page=\d*/g, '')
                    .replace(/[\?&]+$/, '');
                const sep = cleanBaseUrl.includes('?') ? '&' : '?';
                onNavigate(`${cleanBaseUrl}${sep}page=${page}`);
            }
        } else if (!isNaN(page) && (page <= 0 || page > max)) {
            if (onInvalid) {
                onInvalid(
                    `The page number is outside the range of available pages. Please enter a page between 1 and ${max}.`
                );
            }
        }
    }

    return goToPage;
}));