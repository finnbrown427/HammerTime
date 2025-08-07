let debounceTimeout;
let allowSuggestions = false;
let currentFocus = -1;

const apiBaseUrl = window.addressApiBaseUrl;
const locationSearchUrl = `${apiBaseUrl}/search?query=`;

const addressInput = document.getElementById("streetAddress");
const suggestionsDiv = document.getElementById("suggestions");
const dropdown = document.getElementById('suggestions');
suggestionsDiv.style.display = "none";

const knownNzCities = [
    'Whangarei',
    'Auckland',
    'Pukekohe',
    'Hamilton',
    'Cambridge',
    'Tauranga',
    'Whakatāne',
    'Rotorua',
    'Taupō',
    'Gisborne',
    'Napier',
    'Hastings',
    'New Plymouth',
    'Feilding',
    'Palmerston North',
    'Levin',
    'Masterton',
    'Upper Hutt',
    'Lower Hutt',
    'Porirua',
    'Wellington',
    'Nelson',
    'Blenheim',
    'Greymouth',
    'Westport',
    'Ashburton',
    'Christchurch',
    'Timaru',
    'Oamaru',
    'Alexandra',
    'Wanaka',
    'Queenstown',
    'Te Anau',
    'Dunedin',
    'Invercargill'
];


// Hide suggestions when clicking outside
addressInput.addEventListener("focus", () => {
    currentFocus = -1;
    showSuggestions([]);
    dropdown.innerHTML = `<div class="suggestion-warning p-2">No location suggestions are available.</div>
                                    <a class = "p-2 suggestion-item" style= "font-size: small;" tabindex="0" href = "https://www.geoapify.com/">Powered by Geoapify</a>`;
    allowSuggestions = true;
    suggestionsDiv.style.display = "block";
});

addressInput.addEventListener("blur", () => {
    // Allows user to still click on suggestions box content
    setTimeout(() => {
        allowSuggestions = false;
        suggestionsDiv.style.display = "none";
    }, 200);
});

console.log("API Base URL:", window.addressApiBaseUrl);

document.getElementById('streetAddress').addEventListener('input', function () {
    const query = this.value;
    clearTimeout(debounceTimeout);

    const fullUrl = `${locationSearchUrl}${encodeURIComponent(query)}`;
    console.log("Fetching from:", fullUrl);

    debounceTimeout = setTimeout(function () {
        if (query.length > 1) {
            fetch(`${locationSearchUrl}${encodeURIComponent(query)}`)
                .then(response => response.json())
                .then(data => {
                    if (Array.isArray(data[0]) && data[0].length > 0) {
                        const suggestions = data[0]
                            .filter(item => {
                                const props = item.properties || {};
                                return props.city && props.country && props.postcode;
                            })
                            .map(item => {
                                const props = item.properties || {};
                                return {
                                    label: props.formatted || `${props.address_line1 || ''}, ${props.city || ''}, ${props.country || ''}`,
                                    address: props
                                };
                            });

                        const retrievedCity = data[1];

                        if (suggestions.length === 0) {
                            showSuggestions([]);
                            dropdown.innerHTML = `<div class="suggestion-warning p-2">No location suggestions are available.</div>
                                                          <a class= "p-2 suggestion-item" style= "font-size: small;" tabindex="0" href = "https://www.geoapify.com/">Powered by Geoapify</a>`;
                        } else {
                            showSuggestions(suggestions, retrievedCity);
                        }
                    }
                    else {
                        showSuggestions([]);
                        dropdown.innerHTML = `<div class="suggestion-warning p-2">No location suggestions are available.</div>
                                                          <a class= "p-2 suggestion-item" style= "font-size: small;" tabindex="0" href = "https://www.geoapify.com/">Powered by Geoapify</a>`;
                    }
                });
        }
    }, 500);  // Wait 500ms after the last keystroke to prevent a user from creating too many requests
});

function showSuggestions(suggestions, retrievedCity) {
    if(allowSuggestions) {
        currentFocus = -1;
        const dropdown = document.getElementById('suggestions');
        dropdown.innerHTML = '';
        suggestions.forEach(suggestion => {
            const item = document.createElement('div');
            const addr = suggestion.address || {};

            let formattedAddress = addr.address_line1 || '';
            if (addr.suburb) {
                formattedAddress += formattedAddress ? `, ${addr.suburb}` : addr.suburb;
            }
            if (addr.postcode) {
                formattedAddress += formattedAddress ? `, ${addr.postcode}` : addr.postcode;
            }
            if (addr.city) {
                formattedAddress += formattedAddress ? `, ${addr.city}` : addr.city;
            }
            if (addr.country) {
                formattedAddress += formattedAddress ? `, ${addr.country}` : addr.country;
            }

            item.textContent = formattedAddress;
            item.classList.add('suggestion-item');
            item.addEventListener('click', () => selectSuggestion(suggestion, retrievedCity));
            item.tabIndex = 0;
            dropdown.appendChild(item);
        });
        // Add LocationIQ link at the bottom
        const creditLink = document.createElement('a');
        creditLink.href = "https://www.geoapify.com/";
        creditLink.textContent = 'Powered by Geoapify';
        creditLink.className = 'p-2 text-xs block border-t border-gray-200 mt-2';
        creditLink.style.fontSize = 'smaller';
        creditLink.target = '_blank'; // optional: open in new tab
        creditLink.tabIndex = 0;
        creditLink.classList.add('suggestion-item');

        dropdown.appendChild(creditLink);
    }

}

function selectSuggestion(suggestion, retrievedCity) {
    const addr = suggestion.address || {};
    document.getElementById('streetAddress').value = addr.address_line1 || '';
    document.getElementById('suburb').value = addr.suburb || '';
    document.getElementById('postcode').value = addr.postcode || '';

    // Try to force a known city
    const matchCity = knownNzCities.find(city =>
        addr.county && addr.county.toLowerCase().includes(city.toLowerCase())
    ) || knownNzCities.find(city =>
        addr.state && addr.state.toLowerCase().includes(city.toLowerCase())
    ) || addr.city;

    document.getElementById('city').value = matchCity;
    document.getElementById('country').value = addr.country || '';
    document.getElementById('suggestions').innerHTML = '';
}

addressInput.addEventListener('keydown', function(action) {
    const items = suggestionsDiv.getElementsByClassName('suggestion-item');
    const link = suggestionsDiv.getElementsByTagName('a');
    const lastIdx = items.length - 1;

    if (action.key === 'Enter') {
        if (currentFocus > -1 && (items[currentFocus] || link[currentFocus])) {
            action.preventDefault();
            if (items[currentFocus]) {
                items[currentFocus].click();
            } else if (link[currentFocus]) {
                link[currentFocus].click();
            }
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

if (typeof module !== 'undefined') {
    module.exports = {
        showSuggestions,
        selectSuggestion,
    };
}