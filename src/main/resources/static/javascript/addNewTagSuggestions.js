const {addTagUrl, renovationId, editIsPublicURL, removeTagURL, isOwned, checkValidTagUrl} = window.PageData
let tags = window.PageData.tags;
suggestionsId = window.AutocompleteData.suggestionsId;
tagInputId = window.AutocompleteData.tagInputId;

document.addEventListener("DOMContentLoaded", function () {
    const tagNameInput = document.getElementById(tagInputId);
    const suggestions = document.getElementById(suggestionsId);

    const MAX_TAGS = 5;
    let currentFocus = -1;

    suggestions.style.display = 'none';

    tagNameInput.addEventListener('input', function () {
        const currentTagInput = this.value.trim().toLowerCase();
        suggestions.innerHTML = '';
        if (!currentTagInput) {
            suggestions.style.display = 'none';
            return;
        }

        const existingTagList = tags.map(tag => tag.name.toLowerCase());
        const tagNameMatches = allTagNames
            .filter(name => name.toLowerCase().includes(currentTagInput))
            .filter(name => !existingTagList.includes(name.toLowerCase()))
            .sort();

        if (tagNameMatches.length) {
            tagNameMatches.forEach(name => {
                const item = document.createElement('div');
                item.textContent = name;
                item.classList.add('suggestion-item');
                item.tabIndex = 0;
                item.addEventListener('focus', () => {
                    currentFocus = Array.prototype.indexOf.call(suggestions.children, item);
                    addActive(suggestions.children);
                    item.style.outline = 'none';
                });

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

                item.addEventListener('click', () => selectSuggestion(name));
                item.addEventListener('keydown', action => {
                    if (action.key === 'Enter') {
                        selectSuggestion(name);
                    }
                });
                suggestions.appendChild(item);
            });
        } else {
            const warn = document.createElement('div');
            warn.textContent = 'No matching tags';
            warn.classList.add('suggestion-warning');
            suggestions.appendChild(warn);
        }

        suggestions.style.display = 'block';
        currentFocus = -1;
    });

    tagNameInput.addEventListener('keydown', async function (action) {
        const items = suggestions.getElementsByClassName('suggestion-item');
        const lastIdx = items.length - 1;

        if (action.key === 'Enter') {
            action.preventDefault();
            if (currentFocus > -1 && items[currentFocus]) {
                items[currentFocus].click();
            } else {
                const tag = this.value.trim();
                const isClean = await moderateTagName(tag, "tagErrorDiv");
                if (isClean) {
                    selectSuggestion(tag);
                }
            }
        }

        if (action.shiftKey && action.key === 'Tab') {
            if (suggestionsDiv.style.display === 'block') {
                if (currentFocus > 0) {
                    action.preventDefault();
                    currentFocus -= 1;
                    addActive(items);
                } else {
                    removeActive(items);
                }
            }
        } else if (action.key === 'Tab') {
            if (suggestionsDiv.style.display === 'block') {
                if (currentFocus < lastIdx) {
                    action.preventDefault();
                    currentFocus = currentFocus + 1;
                    addActive(items);
                } else {
                    removeActive(items);
                }
            }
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

    // Helper function to highlight the active suggestion
    function addActive(items) {
        // Remove all active classes
        for (let i = 0; i < items.length; i++) {
            items[i].classList.remove('suggestion-active');
        }
        // Add class to current focus
        if (currentFocus >= 0 && currentFocus < items.length) {
            const currentItem = items[currentFocus];
            currentItem.classList.add('suggestion-active');
            currentItem.scrollIntoView({block: "center", behavior: "smooth"});
        }
    }

    function removeActive(items) {
        for (let i = 0; i < items.length; i++) {
            items[i].classList.remove('suggestion-active');
        }
    }

    function selectSuggestion(tagName) {
        fetch(addTagUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                'X-CSRF-TOKEN': csrf_token
            },
            body: new URLSearchParams({
                tagName: tagName.toLowerCase(),
                renovationId: renovationId
            })
        }).then(async response => {
            suggestions.style.display = 'none';
            if (response.headers.get('tagId')) {
                window.location.reload();
            } else {
                tagNameInput.classList.add('is-invalid');
                document.querySelector('.invalid-feedback').textContent = await response.text();
                document.getElementById('hasError').value = true;
            }
        });
    }

    // hide dropdown if clicking away
    document.addEventListener('click', action => {
        if (action.target !== tagNameInput) {
            suggestions.style.display = 'none';
        }
    });


    const isPublicCheckBox = document.querySelector("#publicCheck");
    const addTagsButton = document.getElementById('addTagsButton');
    const tagList = document.getElementById('tagUL');

    if (isPublicCheckBox) {
        isPublicCheckBox.addEventListener("click", function () {
            // Send to the controller using AJAX
            fetch(editIsPublicURL, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-CSRF-TOKEN': csrf_token
                },
                body: new URLSearchParams({
                    isPublic: isPublicCheckBox.checked,
                    renovationId: renovationId
                })
            }).catch(error => console.error("Error:", error));
        });
    }

    function removeTagFromRecord(tagId) {
        fetch(removeTagURL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                'X-CSRF-TOKEN': csrf_token
            },
            body: new URLSearchParams({
                tagId: tagId,
                renovationId: renovationId
            })
        }).then(async response => {
            window.location.reload();
        })
    }

    function updateTagListUI() {
        tagList.innerHTML = ""; // Clear UI list

        tags.forEach(tag => {
            const li = document.createElement("li");
            li.classList.add('tag-li')
            li.classList.add('card')

            const tagText = document.createElement("span");
            tagText.classList.add("tag-text");
            tagText.textContent = tag.name;
            tagText.addEventListener("click", () => {
                li.classList.toggle("expanded");
                tagText.classList.toggle("expanded");
            });
            li.appendChild(tagText);

            const hiddenInput = document.createElement("input");
            hiddenInput.type = "hidden";
            hiddenInput.name = "tags";
            hiddenInput.value = tag.id;
            li.appendChild(hiddenInput);

            if (isOwned) {
                const closeBtn = document.createElement("span");
                closeBtn.classList.add("tag-close-button");
                closeBtn.classList.add("close");
                closeBtn.textContent = "\u00D7";

                closeBtn.setAttribute("tabindex", "0");
                closeBtn.setAttribute("role", "button");

                closeBtn.addEventListener("click", function () {
                    tags = tags.filter(t => t !== tag);
                    li.remove();
                    removeTagFromRecord(hiddenInput.value)
                    checkTagLimit();
                });

                closeBtn.addEventListener("keydown", e => {
                    if (e.key === 'Enter' || e.key === ' ') {
                        e.preventDefault();
                        closeBtn.click();
                    }
                });
                li.appendChild(closeBtn);
            }

            tagList.appendChild(li);
        });
        checkTagLimit();
    }

    // Checks the tag limit and disables/enables the input field
    function checkTagLimit() {
        if (tags.length >= MAX_TAGS) {
            tagNameInput.disabled = true;
            addTagsButton.disabled = true;
        } else {
            tagNameInput.disabled = false;
            addTagsButton.disabled = false;
        }
    }

    if (addTagsButton) {
        addTagsButton.addEventListener("click", async function () {
            const tagName = tagNameInput.value.trim();

            // Run moderation first
            const isClean = await moderateTagName(tagName, "tagErrorDiv");
            if (!isClean) return; // Block submission if toxic

            // If clean, proceed with adding tag
            fetch(addTagUrl, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-CSRF-TOKEN': csrf_token
                },
                body: new URLSearchParams({
                    tagName: tagName,
                    renovationId: renovationId
                })
            })
                .then(async response => {
                    if (response.headers.get("tagId")) {
                        window.location.reload();
                    } else {
                        tagNameInput.classList.add('is-invalid');
                        document.querySelector('.invalid-feedback').textContent = await response.text();
                        document.getElementById('hasError').value = true;
                    }
                });
        });
    }

    updateTagListUI();
});


async function moderateTagName(text, resultId) {
    const moderationUrl = window.AppConfig.moderation_url;
    const output = document.getElementById(resultId);
    const input = document.getElementById(tagInputId);
    function normalizeText(input) {
        return input.replaceAll("1", "i")
            .replaceAll("!", "i")
            .replaceAll("\\(", "c")
            .replaceAll("3", "e")
            .replaceAll("4", "a")
            .replaceAll("@", "a")
            .replaceAll("5", "s")
            .replaceAll("7", "t")
            .replaceAll("0", "o")
            .replaceAll("9", "g")
            .replaceAll("\\$", "s")
            .replaceAll("ā", "a")
            .replaceAll("ē", "e")
            .replaceAll("ī", "i")
            .replaceAll("ō", "o")
            .replaceAll("ū", "u")
            .replaceAll("ä", "a")
            .replaceAll("ë", "e")
            .replaceAll("ï", "i")
            .replaceAll("ö", "o")
            .replaceAll("ü", "u")
            .replaceAll("Ä", "A")
            .replaceAll("Ë", "E")
            .replaceAll("Ï", "I")
            .replaceAll("Ö", "O")
            .replaceAll("Ā", "A")
            .replaceAll("Ē", "E")
            .replaceAll("Ī", "I")
            .replaceAll("Ō", "O")
            .replaceAll("Ū", "U");
    }

    let normalizedText = normalizeText(text);

    // Call the normalization function to account for special characters
    normalizedText = normalizedText.normalize("NFKD").replace(/\p{Diacritic}/gu, "");
    const url = `${checkValidTagUrl}?tagName=${encodeURIComponent(text)}&renovationId=${encodeURIComponent(renovationId)}`;

    try {
        const backendCheck = await fetch(url, {
            method: 'POST',
            headers: {
                'X-CSRF-TOKEN': window.AppConfig.csrf_token
            }
        });

        const validationResult = await backendCheck.json();

        if (validationResult.errored === "true" || validationResult.errored === true) {
            output.innerText = validationResult.message || "Invalid tag";
            output.style.color = "red";
            input.classList.add("is-invalid");
            return false;
        }

        const response = await fetch(moderationUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': window.AppConfig.csrf_token
            },
            body: JSON.stringify({ text: normalizedText })
        });

        const result = await response.json();
        if (!result.attributeScores) throw new Error("Invalid response");

        // Find the max score for safety
        const scores = result.attributeScores;
        const score = Math.max(
            scores.TOXICITY?.summaryScore.value || 0,
            scores.INSULT?.summaryScore.value || 0,
            scores.PROFANITY?.summaryScore.value || 0,
            scores.IDENTITY_ATTACK?.summaryScore.value || 0,
            scores.THREAT?.summaryScore.value || 0,
            scores.SEVERE_TOXICITY?.summaryScore.value || 0
        );

        if (score >= 0.1) {
            output.innerText = `Tag is not following the system language standards`;
            output.style.color = "red";
            input.classList.add("is-invalid");
            return false;
        }

        output.innerText = "";
        input.classList.remove("is-invalid");
        return true;

    } catch (e) {
        console.error("Moderation error:", e);
        output.innerText = "Moderation is not available at this time. Please try again later.";
        output.style.color = "red";
        input.classList.add("is-invalid");
        return false;
    }
}
