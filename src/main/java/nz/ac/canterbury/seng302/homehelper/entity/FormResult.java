package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class reflecting an entry of renovation name, renovationDescription and number of rooms in the house
 * Note the @link{Entity} annotation required for declaring this as a persistence entity
 */
@Entity
public class FormResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 512)
    private String renovationDescription;

    @ElementCollection
    @CollectionTable(name = "form_result_rooms", joinColumns = @JoinColumn(name = "form_result_id"))
    @Column(name = "room")
    /* Chatgpt helped in understanding this in context of a databse - gho74 */
    private List<String> listofrooms;

    @Column
    private LocalDateTime createdTimestamp;

    /**
     * JPA required no-args constructor
     */
    protected FormResult() {}

    /**
     * Creates a new FormResult object
     * @param name name of user
     * @param renovationDescription user's favourite programming renovationDescription
     * @param listofrooms a list of rooms
     */
    public FormResult(String name, String renovationDescription, List<String> listofrooms) {
        this.name = name;
        this.renovationDescription = renovationDescription;
        this.listofrooms = listofrooms;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRenovationDescription() {
        return renovationDescription;
    }

    public List<String> getListofrooms() {return listofrooms;}

    public LocalDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    @Override
    public String toString() {
        return "FormResult{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", renovationDescription='" + renovationDescription + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                '}';
    }
}
