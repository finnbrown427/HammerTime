package nz.ac.canterbury.seng302.homehelper.entity.CalendarComponents;

import nz.ac.canterbury.seng302.homehelper.entity.Task;

import java.time.LocalDate;

public class CalendarTask {
    private Long id;
    private String name;
    private LocalDate date;
    private String key;

    public CalendarTask(Long id, String name, LocalDate date, String key) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.key = date != null ? date.getYear() + "-" + date.getMonthValue() + "-" + date.getDayOfMonth() : "";
    }

    public CalendarTask(Task task) {
        this.id = task.getId();
        this.name = task.getName();
        this.date = task.getDate();
        this.key = date != null ? date.getYear() + "-" + date.getMonthValue() + "-" + date.getDayOfMonth() : "";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
}
