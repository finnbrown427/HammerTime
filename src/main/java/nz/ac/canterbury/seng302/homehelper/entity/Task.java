package nz.ac.canterbury.seng302.homehelper.entity;


import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "renovation_record_task")
public class Task {
    public static final int MAX_DESCRIPTION_LENGTH = 512;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 512)
    private String name;

    @Column(nullable = false, length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(nullable = true)
    private LocalDate date;

    @Column
    private String icon = "wrench-adjustable-circle.svg";

    @Column
    private boolean isDefaultIcon = true;

    // ChatGPT helped here to make sure that there was only a single join table
    @ManyToMany
    @JoinTable(
            name = "task_room",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    private List<Room> rooms;

    @ManyToOne
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    @ManyToMany
    @JoinTable(
            name = "livestream_tasks",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "livestream_id")
    )
    private List<Livestream> livestreams;

    /**
     * JPA required no-args constructor
     */
    public Task() {}

    public Task(RenovationRecord renovationRecord) {
        this.renovationRecord = renovationRecord;
    }

    public Task(RenovationRecord rec, String taskName, String taskDescription, List<Room> rooms, LocalDate dueDate) {
        this.renovationRecord = rec;
        this.name = taskName;
        this.description = taskDescription;
        this.date = dueDate;
        this.rooms = rooms;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    public RenovationRecord getRenovationRecord() {
        return renovationRecord;
    }

    public void setId(Long id) {this.id = id;}

    public Long getId() {return id;}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRenovationRecord(RenovationRecord renovationRecord) {
        this.renovationRecord = renovationRecord;
    }

    public Long getRenovationRecordID() {
        return renovationRecord.getId();
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getIcon() {
        return icon;
    }

    public boolean getIsDefaultIcon() {return isDefaultIcon;}

    public void setIsDefaultIcon(boolean defaultIcon) {isDefaultIcon = defaultIcon;}
}
