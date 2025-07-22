package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;

import java.util.List;

@Entity
@Table(name = "renovation_record_room")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = ValidationLimits.MAX_ROOM_LENGTH)
    private String name;

    @ManyToOne
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    @ManyToMany(mappedBy = "rooms")
    private List<Task> tasks;

    /**
     * JPA required no-args constructor
     */
    public Room() {}

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public Room(RenovationRecord renovationRecord) {
        this.renovationRecord = renovationRecord;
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

    public void setRenovationRecord(RenovationRecord renovationRecord) {
        this.renovationRecord = renovationRecord;
    }

    public Long getRenovationRecordID() {
        return renovationRecord.getId();
    }

    public RenovationRecord getRenovationRecord() {
        return renovationRecord;
    }
}