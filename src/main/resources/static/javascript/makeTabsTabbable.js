// Makes tabs with id 'displayTabs' tabbable for NFR5

function makeTabsTabbable() {
    const tabs = document.querySelectorAll('.nav-tabs .nav-link');
    tabs.forEach(tab => tab.setAttribute('tabindex', '0'));
}

function initTabs() {
    setTimeout(makeTabsTabbable, 50);

    const renovationTabs = document.getElementById('displayTabs');
    if (renovationTabs) {
        renovationTabs.addEventListener('shown.bs.tab', makeTabsTabbable);
    }
}

module.exports = {
    makeTabsTabbable,
    initTabs,
};
