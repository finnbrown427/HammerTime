// Makes tabs with id 'displayTabs' tabbable for NFR5

function makeTabsTabbable() {
    const tabs = document.querySelectorAll('.nav-tabs .nav-link');
    tabs.forEach(tab => tab.setAttribute('tabindex', '0'));
}

function initTabs() {
    setTimeout(makeTabsTabbable, 50);

    const tabsList = document.getElementById('displayTabs');
    if (tabsList) {
        tabsList.addEventListener('shown.bs.tab', makeTabsTabbable);
    }
}

// Export for Node/Jest; auto-init for browser
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { makeTabsTabbable, initTabs };
} else {
    document.addEventListener('DOMContentLoaded', initTabs);
}
