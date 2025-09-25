import { goToPage } from './paginationSearchUtils.js';

document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-pagination="true"]').forEach(widget => {
        const input   = widget.querySelector('.pageInput');
        const button  = widget.querySelector('.goToPageBtn');
        const errorEl = widget.querySelector('.paginationInputError');

        const currentPage = parseInt(widget.dataset.currentPage || '1', 10);
        const maxPage     = parseInt(widget.dataset.max || '1', 10);
        const baseUrl     = widget.dataset.baseUrl || '';

        function navigate(url) {
            sessionStorage.setItem('scrollPosition', window.scrollY);
            window.location.href = url;
        }

        function showError(message) {
            if (!input || !errorEl || !button) return;
            input.classList.add('is-invalid');
            input.style.minWidth = "100px";
            errorEl.textContent = message;
            errorEl.style.display = 'block';
            button.style.display = 'none';
        }

        if (!input || !button || !errorEl) return;

        input.addEventListener('input', () => {
            const page = parseInt(input.value, 10);
            if (!isNaN(page) && page !== currentPage) {
                button.style.display = 'inline-block';
            } else {
                button.style.display = 'none';
            }
            input.style.removeProperty('min-width');
            input.classList.remove('is-invalid');
            errorEl.style.display = 'none';
        });

        input.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                goToPage({
                    page: parseInt(input.value, 10),
                    max: maxPage,
                    currentPage,
                    baseUrl,
                    onNavigate: navigate,
                    onInvalid: showError
                });
            }
        });

        button.addEventListener('click', () => {
            goToPage({
                page: parseInt(input.value, 10),
                max: maxPage,
                currentPage,
                baseUrl,
                onNavigate: navigate,
                onInvalid: showError
            });
        });
    });
});
