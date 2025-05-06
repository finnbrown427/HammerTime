document.addEventListener('DOMContentLoaded', function () {
    const input = document.getElementById('pageInput');
    const button = document.getElementById('goToPageBtn');
    const errorDiv = document.querySelector('.invalid-feedback');
    const currentPage = /*[[${currentPage}]]*/ 1;
    const baseUrl = /*[[${baseUrl}]]*/ '';

    function goToPage(page) {
        const max = parseInt(input.max);

        if (!isNaN(page) && page > 0 && page <= max && page !== currentPage) {
            sessionStorage.setItem('scrollPosition', window.scrollY);
            window.location.href = baseUrl + page;
        } else if (!isNaN(page) && (page <= 0 || page > max)) {
            input.classList.add('is-invalid');
            errorDiv.textContent = `The page number is outside the range of available pages. Please enter a page number between 1 and ${max}.`;
            errorDiv.style.display = 'block';

            button.style.display = 'none';
        }
    }

    input.addEventListener('input', function () {
        const page = parseInt(input.value);
        if (page !== currentPage) {
            button.style.display = 'inline-block';
        } else {
            button.style.display = 'none';
        }

        input.classList.remove('is-invalid');
        errorDiv.style.display = 'none';
    });

    input.addEventListener('keypress', function (e) {
        if (e.key === 'Enter') {
            goToPage(parseInt(input.value));
        }
    });

    button.addEventListener('click', function () {
        goToPage(parseInt(input.value));
    });
});