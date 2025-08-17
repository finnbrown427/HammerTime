let {calendarTaskList, contextPath, renovationRecordId, userOwnsRecord, isSearching} = window.CalendarConfig;

const calendarDates = document.querySelector('.calendar-dates');
const monthYear = document.getElementById('month-year');

let currentDate = new Date();
let currentMonth = currentDate.getMonth();
let currentYear = currentDate.getFullYear();

const urlParams = new URLSearchParams(window.location.search);
const highlightCalendar = urlParams.get('highlightCalendar');
const highlightDate = urlParams.get('highlightDate');

const months = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December'
];

function truncateText(str, maxLength) {
    if (str.length > maxLength) {
        return str.slice(0, maxLength) + '...';
    }
    return str;
}

function renderCalendar(month, year) {
    calendarDates.innerHTML = '';
    monthYear.textContent = `${months[month]} ${year}`;

    const firstDay = new Date(year, month, 1).getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();

    // Add blanks before the first day
    for (let i = 0; i < firstDay; i++) {
        const blank = document.createElement('div');
        blank.classList.add('calendar-blank');
        calendarDates.appendChild(blank);
    }

    const today = new Date();

    //Checking for the day to highlight
    let highlightedDay = null;
    let highlightedMonth = null;
    let highlightedYear = null;

    if (highlightCalendar === 'true' && highlightDate) {
        const [hyear, hmonth, hday] = highlightDate.split('-').map(Number);
        highlightedYear = hyear;
        highlightedMonth = hmonth;
        highlightedDay = hday;
    }

    // Add actual days
    for (let i = 1; i <= daysInMonth; i++) {
        const day = document.createElement('div');
        day.classList.add('calendar-date');
        day.setAttribute('tabindex', '0');

        // Check if this day should be highlighted (original day of task)
        if (highlightCalendar === 'true' &&
            i === highlightedDay &&
            month + 1 === highlightedMonth &&
            year === highlightedYear) {
            day.classList.add('highlight-previous-date');
        }

        if (userOwnsRecord) {
            day.style.cursor = 'pointer';

            day.addEventListener('click', function () {
                const monthStr = String(month + 1).padStart(2, '0');
                const dayStr = String(i).padStart(2, '0');
                const dateStr = `${year}-${monthStr}-${dayStr}`;
                window.location.href = contextPath + `createCalendarTask/${renovationRecordId}?date=${dateStr}&isSearching=${isSearching}`;
            });
        }

        day.addEventListener('keydown', function (e) {
            if (e.key === 'Enter' || e.key === ' ') {
                document.activeElement.click();
            }
        })

        const dayNumber = document.createElement('div');
        dayNumber.classList.add('calendar-date-number');
        dayNumber.textContent = i;
        day.appendChild(dayNumber);

        const taskList = document.createElement('ul');
        taskList.className = 'calendar-task-list';
        taskList.style.padding = '0px';
        const key = `${year}-${month + 1}-${i}`;
        let taskCounter = 0;

        for (let task of calendarTaskList) {
            if (task.date != null && task.key === key && taskCounter < 3) {
                const li = document.createElement('li');
                li.textContent = truncateText(task.name, 15);
                li.classList.add('hover-color');
                li.setAttribute('tabindex', '0');

                // Link click of task to the task details page
                li.style.cursor = 'pointer';
                li.addEventListener('click', function(e) {
                    e.stopPropagation();
                    window.location.href = `${contextPath}taskDetails/${task.id}?returnTo=calendar&date=${key}&isSearching=${isSearching}`;
                });

                li.addEventListener('keydown', (e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                        document.activeElement.click();
                    }
                });

                taskList.appendChild(li);
                taskCounter++;
            } else if (task.date != null && task.key === key && taskCounter === 3) {
                taskList.removeChild(taskList.lastChild);

                const li = document.createElement('li');
                li.innerHTML = `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="task-overflow-icon bi bi-three-dots" viewBox="0 0 16 16">
                    <path d="M3 9.5a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3m5 0a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3m5 0a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3"/>
                </svg>`;

                // li.textContent = "...";
                li.classList.add('task-overflow');
                li.setAttribute('tabindex', '0');
                li.onclick = function (e) {
                    e.stopPropagation();
                    showTaskDropdown(li, key);
                };

                li.addEventListener('keydown', (e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                        e.preventDefault();
                        e.stopPropagation();
                        showTaskDropdown(li, key);
                    }
                });

                taskList.appendChild(li);
                taskCounter++;
            }
        }
        day.appendChild(taskList);
        if (
            i === today.getDate() &&
            year === today.getFullYear() &&
            month === today.getMonth()
        ) {
            day.classList.add('current-date');
            dayNumber.classList.add('current-date-number');
            dayNumber.classList.remove('current-date');
        }
        calendarDates.appendChild(day);
    }

    const totalCells = firstDay + daysInMonth;
    const endBlanks = (7 - (totalCells % 7)) % 7;
    for (let i = 0; i < endBlanks; i++) {
        const blank = document.createElement('div');
        blank.classList.add('calendar-blank');
        calendarDates.appendChild(blank);
    }
}


let onKeydown, onClickOutside, onEscape;
// Chatgpt helped here to set up the task dropdown
function showTaskDropdown(liElement, key) {
    // If a dropdown already exists, remove its listeners and DOM
    const existing = document.querySelector('.task-dropdown');
    if (existing) {
        const oldCell = existing.previousElementSibling.closest('.calendar-date');
        oldCell.removeEventListener('keydown', onKeydown);
        document.removeEventListener('click', onClickOutside);
        document.removeEventListener('keydown', onEscape);

        if (liElement.nextElementSibling === existing) {
            existing.remove();
            return;
        }
        existing.remove();
    }

    // Build new dropdown
    const overflow = calendarTaskList.filter(t => t.key === key && t.date).slice(2);
    const dropdown = document.createElement('div');
    dropdown.className = 'task-dropdown';
    dropdown.setAttribute('tabindex','-1');

    overflow.forEach(task => {
        const item = document.createElement('div');
        item.classList.add('task-dropdown-item','hover-color');
        item.textContent = truncateText(task.name, 15);
        item.setAttribute('tabindex','0');
        item.style.cursor = 'pointer';
        item.addEventListener('click', e => {
            e.stopPropagation();
            window.location.href = `${contextPath}taskDetails/${task.id}?returnTo=calendar&date=${key}&isSearching=${isSearching}`;
        });
        dropdown.appendChild(item);
    });

    liElement.insertAdjacentElement('afterend', dropdown);

    const cell = liElement.closest('.calendar-date');

    // Handle keys
    onKeydown = function(e) {
        const focusables = Array.from(
            cell.querySelectorAll('li[tabindex="0"], .task-dropdown-item[tabindex="0"]')
        );
        const idx = focusables.indexOf(document.activeElement);
        if (idx === -1) return;

        if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            if (document.activeElement === liElement) {
                showTaskDropdown(liElement, key);
            } else {
                document.activeElement.click();
            }
            return;
        }
        if (e.key === 'Escape') {
            teardown();
            return;
        }
        if ((e.key === 'Tab' && e.shiftKey) || e.key === 'ArrowUp') {
            e.preventDefault();
            focusables[(idx - 1 + focusables.length) % focusables.length].focus();
            return;
        }
        if (e.key === 'Tab' || e.key === 'ArrowDown') {
            e.preventDefault();
            focusables[(idx + 1) % focusables.length].focus();
        }
    };

    onClickOutside = function(e) {
        if (!dropdown.contains(e.target) && !liElement.contains(e.target)) teardown();
    };

    onEscape = function(e) {
        if (e.key === 'Escape') teardown();
    };

    cell.addEventListener('keydown', onKeydown);
    document.addEventListener('click', onClickOutside);
    document.addEventListener('keydown', onEscape);
}

function teardown() {
    const existing = document.querySelector('.task-dropdown');
    if (!existing) return;
    const cell = existing.previousElementSibling.closest('.calendar-date');
    existing.remove();
    cell.removeEventListener('keydown', onKeydown);
    document.removeEventListener('click', onClickOutside);
    document.removeEventListener('keydown', onEscape);
}



function setCalendarDate(date) {
    currentDate = date.split('-');
    currentMonth = parseInt(currentDate[1], 10) - 1; // JS months are 0 indexed
    currentYear = parseInt(currentDate[0], 10);
    renderCalendar(currentMonth, currentYear);
}

// Month navigation button logic from: https://dev.to/wizdomtek/creating-a-dynamic-calendar-using-html-css-and-javascript-29m
const previousMonthButton = document.getElementById('prev-month')

previousMonthButton.addEventListener('click', () => {
    currentMonth--;
    if (currentMonth < 0) {
        currentMonth = 11;
        currentYear--;
    }
    renderCalendar(currentMonth, currentYear);
});

const nextMonthButton = document.getElementById('next-month')

nextMonthButton.addEventListener('click', () => {
    currentMonth++;
    if (currentMonth > 11) {
        currentMonth = 0;
        currentYear++;
    }
    renderCalendar(currentMonth, currentYear);
});

renderCalendar(currentMonth, currentYear);