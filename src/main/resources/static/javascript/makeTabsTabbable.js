// /javascript/makeTabsTabbable.js
export function makeTabsTabbable() {
    const tabs = document.querySelectorAll('.nav-tabs .nav-link');
    tabs.forEach(tab => tab.setAttribute('tabindex', '0'));
}

export function initTabs() {
    setTimeout(makeTabsTabbable, 50);

    const tabsList = document.getElementById('displayTabs');
    if (tabsList) {
        tabsList.addEventListener('shown.bs.tab', makeTabsTabbable);
    }
}

document.addEventListener('DOMContentLoaded', initTabs);
