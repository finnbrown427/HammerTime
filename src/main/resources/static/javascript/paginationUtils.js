function goToPage({ page, max, currentPage, baseUrl, onNavigate, onInvalid }) {
    if (!isNaN(page) && page > 0 && page <= max) {
        if (page !== currentPage && onNavigate) {
            const cleanBaseUrl = baseUrl.replace(/[?&]page=\d*/g, '').replace(/[\?&]+$/, '');
            const separator = cleanBaseUrl.includes('?') ? '&' : '?';
            onNavigate(`${cleanBaseUrl}${separator}page=${page}`);
        }
    } else if (!isNaN(page) && (page <= 0 || page > max)) {
        if (onInvalid) {
            onInvalid(`The page number is outside the range of available pages. Please enter a page between 1 and ${max}.`);
        }
    }
}

export { goToPage };
