const { calendarTaskList } = window.CalendarConfig;

const calendarDates = document.querySelector('.calendar-dates');
const monthYear = document.getElementById('month-year');

let currentDate = new Date();
let currentMonth = currentDate.getMonth();
let currentYear = currentDate.getFullYear();

const months = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December'
];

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

        const dayNumber = document.createElement('div');
        dayNumber.classList.add('calendar-date-number');
        dayNumber.textContent = i;
        day.appendChild(dayNumber);

        const taskList = document.createElement('ul');
        taskList.className = 'calendar-task-list';
        const key = `${year}-${month+1}-${i}`;
        let taskCounter = 0;
        for (let task of calendarTaskList) {
            if (task.date != null && task.key === key && taskCounter < 3) {
                const li = document.createElement('li');
                li.textContent = task.name;
                taskList.appendChild(li);
                taskCounter++;
            } else if (task.date != null && task.key === key && taskCounter === 3) {
                taskList.removeChild(taskList.lastChild);

                const li = document.createElement('li');
                li.textContent = "...";
                li.classList.add('task-overflow');
                li.onclick = function(e) {
                    e.stopPropagation();
                    showTaskDropdown(e.target, key);
                };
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
        day.onclick = function(e) {
            e.stopPropagation();
            // openTaskModal(i, month, year);
        };
        calendarDates.appendChild(day);
    }

    calendarDates.addEventListener('click', (e) => {
        if (e.target.textContent !== '') {
            alert(`You clicked on ${e.target.textContent} ${months[currentMonth]} ${currentYear}`);
        }
    });

}

// AI helped here to set up the task dropdown
function showTaskDropdown(liElement, key) {
    const existingDropdown = document.querySelector('.task-dropdown');
    if (existingDropdown) {
        existingDropdown.remove();
    }

    // filter the first 2 days out if dropdown is needed
    const tasksForDay = calendarTaskList.filter(task => task.key === key && task.date != null).slice(2);

    const dropdown = document.createElement('div');
    dropdown.className = 'task-dropdown';

    tasksForDay.forEach(task => {
        const taskDiv = document.createElement('div');
        taskDiv.className = 'task-dropdown-item';
        taskDiv.textContent = task.name;
        dropdown.appendChild(taskDiv);
    });

    const rect = liElement.getBoundingClientRect();
    dropdown.style.position = 'absolute';
    dropdown.style.top = `${rect.bottom + window.scrollY}px`;
    dropdown.style.left = `${rect.left + window.scrollX}px`;

    document.body.appendChild(dropdown);

    document.addEventListener('click', function onClickOutside(event) {
        if (!dropdown.contains(event.target) && event.target !== liElement) {
            dropdown.remove();
            document.removeEventListener('click', onClickOutside);
        }
    });
}

renderCalendar(currentMonth, currentYear);
