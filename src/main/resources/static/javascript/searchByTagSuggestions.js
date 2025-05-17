const { allTagNames, csrf_token } = window.AppConfig;
let {suggestionsId, tagInputId} = window.AutocompleteData;

const tagNameInput = document.getElementById(tagInputId);
const suggestions = document.getElementById(suggestionsId);
let currentFocus = -1;

suggestions.style.display = 'none';

tagNameInput.addEventListener('input', function() {
    const currentTagInput = this.value.trim().toLowerCase();
    suggestions.innerHTML = '';
    if (!currentTagInput) {
        suggestions.style.display = 'none';
        return;
    }

    const tagNameMatches = allTagNames
        .filter(name => name.toLowerCase().includes(currentTagInput))
        .sort();

    console.log('here')

    if (tagNameMatches.length) {
        tagNameMatches.forEach(name => {
            const item = document.createElement('div');
            item.textContent = name;
            item.classList.add('suggestion-item');
            item.tabIndex = 0;

            // Add hover event listeners
            item.addEventListener('mouseenter', () => {
                // Find index of this item
                currentFocus = Array.prototype.indexOf.call(suggestions.children, item);
                addActive(suggestions.children);
            });
            item.addEventListener('mouseleave', () => {
                // Optionally, clear highlight on mouse leave
                currentFocus = -1;
                addActive(suggestions.children);
            });

            // item.addEventListener('click', () => selectSuggestion(name));
            // item.addEventListener('keydown', action => {
            //     if (action.key === 'Enter') {
            //         selectSuggestion(name);
            //     }
            // });
            suggestions.appendChild(item);
        });
    } else {
        suggestions.style.display = 'none';
    }

    suggestions.style.display = 'block';
    currentFocus = -1;
});

tagNameInput.addEventListener('keydown', function(action) {
    const items = suggestions.getElementsByClassName('suggestion-item');
    if (action.key === 'Enter') {
        action.preventDefault();
        if (currentFocus > -1 && items[currentFocus]) {
            items[currentFocus].click();
        }
        // } else {
        //     selectSuggestion(this.value.trim());
        // }
    }
    if (action.key === 'ArrowDown' || action.key === 'Tab') {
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
        items[currentFocus].classList.add('suggestion-active');
    }
}