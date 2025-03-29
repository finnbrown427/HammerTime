package nz.ac.canterbury.seng302.homehelper.service;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

}