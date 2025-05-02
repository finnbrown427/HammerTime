// This script toggles the visibility of the search form when the search button is clicked

document.addEventListener("DOMContentLoaded", function () {
    const searchButton = document.querySelector("#searchButton");
    const searchForm = document.getElementById("searchForm");

    searchButton.addEventListener("click", function () {
        searchForm.hidden = !searchForm.hidden;
        console.log("Search button clicked, toggling search form visibility");
    });
});