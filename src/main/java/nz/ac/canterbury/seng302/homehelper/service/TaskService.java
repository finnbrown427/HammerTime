package nz.ac.canterbury.seng302.homehelper.service;
import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository TASK_REPOSITORY;

    @Autowired
    public TaskService(TaskRepository TaskRepository) {
        this.TASK_REPOSITORY = TaskRepository;
    }

    /**
     * Saves a task to the database
     * @param renovationTask task to save
     */
    public void saveTask(Task renovationTask) {
        TASK_REPOSITORY.save(renovationTask);
    }

    /**
     * Finds a task by its ID, making sure to initialize the rooms collection so not to run into a LazyInitializationException
     * Used ChatGPT to generate this method
     * @param taskId ID of the task to find
     * @return the task with the given ID
     */
    @Transactional
    public Task getTaskWithRooms(Long taskId) {
        Task task = TASK_REPOSITORY.findById(taskId).orElseThrow(() -> new EntityNotFoundException("Task not found"));
        Hibernate.initialize(task.getRooms()); // Initialize the collection
        return task;
    }

    /**
     * Finds a task by its ID
     * @param taskId ID of the task to find
     * @return the task with the given ID
     */
    public Task getTaskById(Long taskId) {
        return TASK_REPOSITORY.findById(taskId).orElseThrow(() -> new EntityNotFoundException("Task not found"));
    }

    /**
     * Finds all tasks by their renovation record ID
     * @param renovationRecordId ID of the renovation record to find tasks for
     * @return a list of tasks with the given renovation record ID
     */
    public Page<Task> getPageableTasksFromRenovationId(Long renovationRecordId, Pageable pageable) {
        return(TASK_REPOSITORY.FindByRenovationRecordId(renovationRecordId, pageable));
    }

    /**
     * Saves an edited task to the database
     * @param task task to update
     */
    public void saveEdits(Task task, String name, String description, LocalDate dueDate, List<Room> rooms) {
        task.setName(name);
        task.setDescription(description);
        task.setDate(dueDate);
        task.setRooms(rooms);

        TASK_REPOSITORY.save(task);
    }
}