const { allTagNames, csrf_token } = window.AppConfig;
let {suggestionsId, tagInputId} = window.AutocompleteData;

const tagNameInput = document.getElementById(tagInputId);
const suggestions = document.getElementById(suggestionsId);
let currentFocus = -1;

suggestions.innerHTML = `
    <div class="title-above-tag-suggestions">Tags:</div>
    <div id="selected-section-container" class="selected-section-container">
        <p class="selected-section-title">Selected Tags:</p>
        <ul id="selected-section" class="selected-section" style="padding-inline-start: 10px; padding-inline-end: 10px"></ul>
    </div>
    <hr id="suggestions-divider" class="suggestions-divider" style="display:none">
    <div id="suggestion-items" class="suggestion-items"></div>`;
suggestions.style.display = 'none';

const selectedSection = document.getElementById('selected-section');
const selectedSectionContainer = document.getElementById('selected-section-container');
const divider = document.getElementById('suggestions-divider');
const suggestionsContainer = document.getElementById('suggestion-items');
const tagSuggestionsTitle = suggestions.querySelector('.title-above-tag-suggestions');

tagNameInput.addEventListener('input', onInput);

let selectedTags = [];

selectedSection.style.display = 'none';
selectedSectionContainer.style.display = 'none';

function onInput() {
    const currentTagInput = this.value.trim().toLowerCase();
    suggestionsContainer.innerHTML = '';
    if (!currentTagInput && selectedTags.length === 0) {
        suggestions.style.display = 'none';
        tagSuggestionsTitle.style.display = 'block';
        return;
    } else if (!currentTagInput && selectedTags.length > 0) {
        suggestionsContainer.style.display = 'none';
        divider.style.display = 'none';
        suggestions.style.display = 'block';
        selectedSectionContainer.style.display = 'block';
        tagSuggestionsTitle.style.display = 'none';
        return;
    }

    const tagNameMatches = allTagNames
        .filter(name => name.toLowerCase().includes(currentTagInput) && !selectedTags.includes(name))
        .sort();

    if (tagNameMatches.length) {
        tagNameMatches.forEach(name => {
            const item = document.createElement('div');
            item.textContent = name;
            item.classList.add('suggestion-item');
            item.tabIndex = -1;

            // Add hover event listeners
            item.addEventListener('mouseenter', () => {
                currentFocus = Array.prototype.indexOf.call(suggestionsContainer.children, item);
                addActive(suggestionsContainer.children);
            });
            item.addEventListener('mouseleave', () => {
                currentFocus = -1;
                addActive(suggestionsContainer.children);
            });

            item.addEventListener('click', () => addToSearch(name));
            suggestionsContainer.appendChild(item);
        });
        suggestionsContainer.style.display = 'block';
        divider.style.display = selectedTags.length ? 'block' : 'none';
        suggestions.style.display = 'block';
        currentFocus = -1;
    } else {
        suggestionsContainer.style.display = 'none';
        divider.style.display = 'none';
        suggestions.style.display = selectedTags.length ? 'block' : 'none';
    }
}

tagNameInput.addEventListener('keydown', function(action) {
    const items = suggestionsContainer.getElementsByClassName('suggestion-item');
    const lastIdx = items.length - 1;

    if (action.key === 'Enter') {
        if (currentFocus > -1 && items[currentFocus]) {
            action.preventDefault();
            items[currentFocus].click();
        }
        return;
    }
    if (action.key === 'ArrowDown') {
        action.preventDefault();
        currentFocus++;
        if (items[currentFocus]) {
            items[currentFocus].tabIndex++;
        } else {
            currentFocus = 0;
            items[currentFocus].tabIndex = 0;
        }
        addActive(items);
    }
    if (action.shiftKey && action.key === 'Tab') {
        action.preventDefault();
        currentFocus--;
        if (items[currentFocus]) {
            items[currentFocus].tabIndex--;
        } else {
            currentFocus = items.length - 1;
            items[currentFocus].tabIndex = currentFocus;
        }
        addActive(items);
    }
    else if (action.key === 'Tab') {
        if (suggestionsContainer.style.display === 'block') {
            if (currentFocus < lastIdx) {
                action.preventDefault();
                currentFocus = currentFocus + 1;
                addActive(items);
            } else {
                removeActive(items);
            }
        }
    }
    if (action.key === 'ArrowUp') {
        action.preventDefault();
        currentFocus--;
        if (items[currentFocus]) {
            items[currentFocus].tabIndex--;
        } else {
            currentFocus = items.length - 1;
            items[currentFocus].tabIndex = currentFocus;
        }
        addActive(items);
    }
});

function addActive(items) {
    // Remove all active classes
    for (let i = 0; i < items.length; i++) {
        items[i].classList.remove('suggestion-active');
    }
    // Add class to current focus
    if (currentFocus >= 0 && currentFocus < items.length) {
        const currentItem = items[currentFocus];
        currentItem.classList.add('suggestion-active');
        currentItem.scrollIntoView({ block: "center", behavior: "smooth" });
    }
}

function removeActive(items) {
    for (let i = 0; i < items.length; i++) {
        items[i].classList.remove('suggestion-active');
    }
}

// hide dropdown if clicking away
document.addEventListener('click', action => {
    if (action.target !== tagNameInput && !suggestions.contains(action.target)) {
        suggestionsContainer.style.display = 'none';
        divider.style.display            = 'none';
        suggestions.style.display        = selectedTags.length ? 'block' : 'none';
    }
});

function addToSearch(name) {
    selectedTags.push(name);

    const li = document.createElement('li');
    li.classList.add('tag-li', 'card');

    const tagText = document.createElement('span');
    tagText.classList.add('tag-text');
    tagText.textContent = name;
    tagText.addEventListener("click", () => {
        li.classList.toggle("expanded");
        tagText.classList.toggle("expanded");
    });
    li.appendChild(tagText);

    const hiddenInput = document.createElement('input');
    hiddenInput.type = 'hidden';
    hiddenInput.name = 'tags';
    hiddenInput.value = name;
    li.appendChild(hiddenInput);

    const closeBtn = document.createElement("span");
    closeBtn.classList.add("tag-close-button");
    closeBtn.classList.add("close");
    closeBtn.textContent = "\u00D7";

    closeBtn.setAttribute("tabindex","0");
    closeBtn.setAttribute("role","button");

    closeBtn.addEventListener("click", function () {
        li.remove();
        selectedTags = selectedTags.filter(tag => tag !== name);
        if (selectedTags.length === 0) {
            suggestions.style.display = 'none';
            selectedSectionContainer.style.display = 'none';
            tagSuggestionsTitle.style.display = 'block';
        }
        divider.style.display = selectedTags.length ? 'block' : 'none';
        suggestions.style.display = selectedTags.length ? 'block' : 'none';
        tagNameInput.focus();
    });

    closeBtn.addEventListener("keydown", e => {
        if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            closeBtn.click();
        }
    });
    li.appendChild(closeBtn);

    selectedSection.appendChild(li);

    divider.style.display   = 'none';
    selectedSection.style.display = '';
    selectedSection.style.display = '';

    tagNameInput.value = '';

    onInput.call(tagNameInput);
}