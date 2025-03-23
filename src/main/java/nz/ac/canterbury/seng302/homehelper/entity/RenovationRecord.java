package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity class reflecting an entry of renovation name, renovationDescription and number of rooms in the house
 * Note the @link{Entity} annotation required for declaring this as a persistence entity
 */
@Entity
public class RenovationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 512)
    private String renovationDescription;

    @ElementCollection
    @CollectionTable(name = "renovation_record_rooms", joinColumns = @JoinColumn(name = "renovation_record_id"))
    @Column(name = "room")
    private List<String> rooms;

    @Column
    private LocalDateTime createdTimestamp;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    /**
     * JPA required no-args constructor
     */
    protected RenovationRecord() {}

    /**
     * Creates a new RenovationRecord object
     * @param name name of user
     * @param renovationDescription user's favourite programming renovationDescription
     * @param rooms a list of rooms that can be optionally added
     */

    public RenovationRecord(String name, String renovationDescription, List<String> rooms, Account account) {
        this.name = name;
        this.renovationDescription = renovationDescription;
        this.rooms = rooms;
        this.account = account;
    }

    // Getter and Setter for 'id'
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }



    // Getter and Setter for 'name'
    public String getName() {
        return name;
    }

    public String getRenovationDescription() {
        return renovationDescription;
    }

    public LocalDateTime getCreatedTimestamp() {
            return createdTimestamp;
        }

    public List<String> getRooms() {
        return rooms;
    }

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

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
