// This script toggles the visibility of the search form when the search button is clicked

document.addEventListener("DOMContentLoaded", function () {
    const searchButton = document.querySelector("#searchButton");
    const searchForm = document.getElementById("searchForm");
    const closeSearch = document.getElementById("closeSearch");

    searchButton.addEventListener("click", function () {
        searchForm.classList.remove("d-none");
        searchButton.classList.add("d-none");
    });

    closeSearch.addEventListener("click", function () {
        searchForm.classList.add("d-none");
        searchButton.classList.remove("d-none");
    });
});