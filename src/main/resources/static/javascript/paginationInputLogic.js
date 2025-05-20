import { goToPage } from './paginationUtils.js';

document.addEventListener('DOMContentLoaded', function () {
    const input = document.getElementById('pageInput');
    const button = document.getElementById('goToPageBtn');
    const errorDiv = document.getElementById('paginationInputError');

    const currentPage = window.currentPage || 1;
    const baseUrl = window.baseUrl || '';

    function navigate(url) {
        sessionStorage.setItem('scrollPosition', window.scrollY);
        window.location.href = url;
    }

    function showError(message) {
        input.classList.add('is-invalid');
        input.style.minWidth = "100px";
        errorDiv.textContent = message;
        errorDiv.style.display = 'block';
        button.style.display = 'none';
    }

    if (input) {
        const maxPage = parseInt(input.getAttribute('max'));

        input.addEventListener('input', function () {
            const page = parseInt(input.value);
            if (!isNaN(page) && page !== currentPage) {
                button.style.display = 'inline-block';
            } else {
                button.style.display = 'none';
            }

            input.style.removeProperty('min-width');
            input.classList.remove('is-invalid');
            errorDiv.style.display = 'none';
        });

        input.addEventListener('keypress', function (e) {
            if (e.key === 'Enter') {
                goToPage({ page: parseInt(input.value), max: maxPage, currentPage, baseUrl, onNavigate: navigate, onInvalid: showError });
            }
        });

        button.addEventListener('click', function () {
            goToPage({ page: parseInt(input.value), max: maxPage, currentPage, baseUrl, onNavigate: navigate, onInvalid: showError });
        });
    }
});
