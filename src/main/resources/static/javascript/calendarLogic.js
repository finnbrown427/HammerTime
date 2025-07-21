const {calendarTaskList, contextPath, renovationRecordId} = window.CalendarConfig;

const calendarDates = document.querySelector('.calendar-dates');
const monthYear = document.getElementById('month-year');

let currentDate = new Date();
let currentMonth = currentDate.getMonth();
let currentYear = currentDate.getFullYear();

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

    // Add actual days
    for (let i = 1; i <= daysInMonth; i++) {
        const day = document.createElement('div');
        day.classList.add('calendar-date');
        day.setAttribute('tabindex', '0');


        day.addEventListener('click', function () {
            const monthStr = String(month + 1).padStart(2, '0');
            const dayStr = String(i).padStart(2, '0');
            const dateStr = `${year}-${monthStr}-${dayStr}`;
            window.location.href = contextPath + `createCalendarTask/${renovationRecordId}?date=${dateStr}`;
        });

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
                    window.location.href = contextPath + "taskDetails/" + task.id;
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
                li.innerHTML = `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-three-dots" viewBox="0 0 16 16">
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
                        document.activeElement.click();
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

// AI helped here to set up the task dropdown
function showTaskDropdown(liElement, key) {
    const existingDropdown = document.querySelector('.task-dropdown');
    if (existingDropdown) {
        if (liElement.nextElementSibling === existingDropdown) {
            existingDropdown.remove();
            document.removeEventListener('click', onClickOutside);
            return;
        }
        existingDropdown.remove();
        document.removeEventListener('click', onClickOutside);
    }
    const allTasksForDay = calendarTaskList.filter(task => task.key === key && task.date != null);

    const overflowTasks = allTasksForDay.slice(2);

    const dropdown = document.createElement('div');
    dropdown.className = 'task-dropdown';
    dropdown.setAttribute('tabindex', '-1');

    const taskItems = [];
    overflowTasks.forEach(task => {
        const taskDiv = document.createElement('div');
        taskDiv.classList.add('task-dropdown-item', 'hover-color');
        taskDiv.textContent = truncateText(task.name, 15);
        taskDiv.setAttribute('tabindex', '0');
        taskDiv.style.cursor = 'pointer';

        taskDiv.addEventListener('click', function(e) {
            e.stopPropagation();
            window.location.href = contextPath + "taskDetails/" + task.id;
        });

        taskDiv.addEventListener('mouseenter', () => taskDiv.classList.add('highlight'));
        taskDiv.addEventListener('mouseleave', () => taskDiv.classList.remove('highlight'));
        taskDiv.addEventListener('focus', () => taskDiv.classList.add('highlight'));
        taskDiv.addEventListener('blur', () => taskDiv.classList.remove('highlight'));

        dropdown.appendChild(taskDiv);
        taskItems.push(taskDiv);
    });

    liElement.insertAdjacentElement('afterend', dropdown);

    // Combine all tasks from the calendar day to create a tabbable cycle
    const calendarCell = liElement.closest('.calendar-date');
    const visibleTaskElements = Array.from(calendarCell.querySelectorAll('li.hover-color[tabindex="0"]'));
    const allFocusableTasks = [...visibleTaskElements, ...taskItems];

    if (allFocusableTasks.length > 0) {
        allFocusableTasks[0].focus();
    }

    dropdown.addEventListener('keydown', (e) => {
        const focusedIndex = allFocusableTasks.indexOf(document.activeElement);
        if (focusedIndex === -1) return;

        if (e.key === 'ArrowUp' || (e.key === 'Tab' && e.shiftKey)) {
            e.preventDefault();
            const prevIndex = (focusedIndex - 1 + allFocusableTasks.length) % allFocusableTasks.length;
            allFocusableTasks[prevIndex].focus();
        } else if (e.key === 'ArrowDown' || e.key === 'Tab') {
            e.preventDefault();
            const nextIndex = (focusedIndex + 1) % allFocusableTasks.length;
            allFocusableTasks[nextIndex].focus();
        } else if (e.key === 'Enter' || e.key === ' ') {
            document.activeElement.click();
        } else if (e.key === 'Escape') {
            dropdown.remove();
            document.removeEventListener('click', onClickOutside);
        }
    });

    function onClickOutside(event) {
        if (!dropdown.contains(event.target) && !liElement.contains(event.target)) {
            dropdown.remove();
            document.removeEventListener('click', onClickOutside);
        }
    }
    document.addEventListener('click', onClickOutside);
}


function setCalendarDate(date) {
    currentDate = date.split('-');
    currentMonth = parseInt(currentDate[1], 10) - 1; // JS months are 0 indexed
    currentYear = currentDate[0];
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