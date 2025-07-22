package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class reflecting an entry of renovation name, renovationDescription and number of rooms in the house
 * Note the @link{Entity} annotation required for declaring this as a persistence entity
 */
@Entity
public class RenovationRecord {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "renovation_record_id")
    private Long id;

    @Column(nullable = false, length = ValidationLimits.MAX_TASK_NAME_LENGTH)
    private String name;

    @Column(nullable = false, length = ValidationLimits.MAX_DESCRIPTION_LENGTH)
    private String renovationDescription;

    @Column(name = "room")
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "renovation_record_id")
    private List<Room> rooms;

    @Column
    private LocalDateTime createdTimestamp;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(name = "task")
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "renovation_record_id")
    private List<Task> tasks;

    @ManyToMany
    @JoinTable( name = "record_tag",
            joinColumns = @JoinColumn(name = "renovation_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private List<Tag> tags;

    @Column
    private Boolean isPublic;

    @OneToOne
    @JoinColumn(name="address_id", referencedColumnName = "id")
    private Address address;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "renovation_record_id")
    private List<Livestream> streams;

    /**
     * JPA required no-args constructor
     */
    protected RenovationRecord() {}

    /**
     * Creates a new RenovationRecord object
     * @param name name of user
     * @param renovationDescription user's favourite programming renovationDescription
     * @param room a list of rooms that can be optionally added
     */
    public RenovationRecord(String name, String renovationDescription, List<Room> room, Account account, List<Task> tasks) {
        this.name = name;
        this.renovationDescription = renovationDescription;
        this.rooms = room;
        this.account = account;
        this.tasks = tasks;
        this.isPublic = false;
        this.tags = new ArrayList<>();
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
    this.isPublic = isPublic;
}

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void setRenovationDescription(String renovationDescription) {
        this.renovationDescription = renovationDescription;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    public String getName() {
        return name;
    }

    public String getRenovationDescription() {
        return renovationDescription;
    }

    public LocalDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public List<Tag> getTags () {return tags;}

    public void setTags (List<Tag> tags){this.tags = tags;}

    public void addTag (Tag tag) {this.tags.add(tag);}


    @Override
    public String toString() {
        return "RenovationRecord{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", renovationDescription='" + renovationDescription + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                '}';
    }
}
