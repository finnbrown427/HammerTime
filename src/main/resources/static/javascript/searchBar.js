// This script toggles the visibility of the search form when the search button is clicked and does live handling of
// screen resizing

const LARGE_SCREEN_SIZE = 992; // Bootstrap's breakpoint for large screens
const MAX_SEARCH_LENGTH = 64; // Maximum characters allowed in search

document.addEventListener("DOMContentLoaded", () => {
    const searchButton = document.getElementById("searchButton");
    const closeSearch = document.getElementById("closeSearch");
    const searchForm = document.getElementById("searchForm");
    const homeHelperLogo = document.getElementById("homeHelperLogo");
    const searchInput = searchForm ? searchForm.querySelector("input") : null;

    const updateLogoVisibility = () => {
        if (homeHelperLogo) {
            if (window.innerWidth < LARGE_SCREEN_SIZE && !searchForm.classList.contains("d-none")) {
                homeHelperLogo.classList.add("d-none");
            } else {
                homeHelperLogo.classList.remove("d-none");
            }
        }
    };

    const showErrorMessage = (message) => {
        // Remove any existing error message
        const existingError = document.getElementById("search-error-message");
        if (existingError) {
            existingError.remove();
        }

        // Create and show error message
        const errorDiv = document.createElement("div");
        errorDiv.id = "search-error-message";
        errorDiv.className = "alert alert-danger mt-2 mx-3";
        errorDiv.style.fontSize = "0.875rem";
        errorDiv.style.marginBottom = "0";
        errorDiv.textContent = message;

        const navbar = searchForm.closest('nav');
        if (navbar && navbar.parentNode) {
            navbar.parentNode.insertBefore(errorDiv, navbar.nextSibling);
        }

        const searchInput = document.getElementById("search")
        searchInput.classList.add("is-invalid")

    };

    const hideErrorMessage = () => {
        const existingError = document.getElementById("search-error-message");
        if (existingError) {
            existingError.remove();
        }
        const searchInput = document.getElementById("search")
        searchInput.classList.remove("is-invalid")
    };

    // Add form submission validation
    if (searchForm && searchInput) {
        searchForm.addEventListener("submit", (e) => {
            if (searchInput.value.length > MAX_SEARCH_LENGTH) {
                e.preventDefault();
                showErrorMessage("Search query must be 64 characters or fewer.");
                return false;
            }
            hideErrorMessage();
        });

        // Hide error message when user starts typing to fix the issue
        searchInput.addEventListener("input", () => {
            if (searchInput.value.length <= MAX_SEARCH_LENGTH) {
                hideErrorMessage();
            }
        });
    }
    if (searchButton) {
        searchButton.addEventListener("click", () => {
            searchForm.classList.remove("d-none");
            searchButton.classList.add("d-none");
            const searchInput = searchForm.querySelector("input");
            if (searchInput) {
                searchInput.focus();
            }
            updateLogoVisibility();
            hideErrorMessage();
        });
    }
    if (closeSearch) {
        closeSearch.addEventListener("click", () => {
            searchForm.classList.add("d-none");
            searchButton.classList.remove("d-none");
            updateLogoVisibility();
        });
    }

    window.addEventListener("resize", updateLogoVisibility);
});