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

// function openTaskModal(day, month, year) {
//     const modal = document.getElementById('task-modal');
//     const modalTitle = document.getElementById('modal-date-title');
//     const taskInput = document.getElementById('task-input');
//     modal.style.display = 'flex';
//     modalTitle.textContent = `Add Task for ${day} ${months[month]} ${year}`;
//     taskInput.value = '';
//     taskInput.focus();
//     modal.setAttribute('data-day', day);
//     modal.setAttribute('data-month', month);
//     modal.setAttribute('data-year', year);
// }

// function closeTaskModal() {
//     document.getElementById('task-modal').style.display = 'none';
// }
//
// document.getElementById('close-modal').onclick = closeTaskModal;
// document.getElementById('task-modal').onclick = function(e) {
//     if (e.target === this) closeTaskModal();
// };

// document.getElementById('save-task').onclick = function() {
//     const modal = document.getElementById('task-modal');
//     const day = modal.getAttribute('data-day');
//     const month = modal.getAttribute('data-month');
//     const year = modal.getAttribute('data-year');
//     const key = `${year}-${month}-${day}`;
//     const task = document.getElementById('task-input').value.trim();
//     if (task) {
//         if (!taskList[key]) taskList[key] = [];
//         taskList[key].push(task);
//     }
//     closeTaskModal();
//     renderCalendar(currentMonth, currentYear);
// };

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
        // Add day number
        const dayNumber = document.createElement('div');
        dayNumber.classList.add('calendar-date-number');
        dayNumber.textContent = i;
        day.appendChild(dayNumber);

        const taskList = document.createElement('ul');
        taskList.className = 'calendar-task-list';
        const key = `${year}-${month}-${i}`;
        console.log(key);
        console.log(calendarTaskList);
        for (let task of calendarTaskList) {
            if (task.date != null && task.key === key) {
                const li = document.createElement('li');
                li.textContent = task.name;
                taskList.appendChild(li);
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

renderCalendar(currentMonth, currentYear);
