// This script toggles the visibility of the search form when the search button is clicked and does live handling of
// screen resizing

const LARGE_SCREEN_SIZE = 992; // Bootstrap's breakpoint for large screens

document.addEventListener("DOMContentLoaded", () => {
    const searchButton = document.getElementById("searchButton");
    const closeSearch = document.getElementById("closeSearch");
    const searchForm = document.getElementById("searchForm");
    const homeHelperLogo = document.getElementById("homeHelperLogo");

    const updateLogoVisibility = () => {
        if (homeHelperLogo) {
            if (window.innerWidth < LARGE_SCREEN_SIZE && !searchForm.classList.contains("d-none")) {
                homeHelperLogo.classList.add("d-none");
            } else {
                homeHelperLogo.classList.remove("d-none");
            }
        }
    };
    if (searchButton) {
        searchButton.addEventListener("click", () => {
            searchForm.classList.remove("d-none");
            searchButton.classList.add("d-none");
            const searchInput = searchForm.querySelector("input");
            if (searchInput) {
                searchInput.focus();
            }
            updateLogoVisibility();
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