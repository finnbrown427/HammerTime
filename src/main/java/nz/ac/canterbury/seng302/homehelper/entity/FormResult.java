package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity class reflecting an entry of name, and favourite programming language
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
    private String language;

    @ElementCollection
    @CollectionTable(name = "form_result_rooms", joinColumns = @JoinColumn(name = "form_result_id"))
    @Column(name = "room")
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
     * @param language user's favourite programming language
     * @param listofrooms a list of rooms
     */
    public FormResult(String name, String language, List<String> listofrooms) {
        this.name = name;
        this.language = language;
        this.listofrooms = listofrooms;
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

    public void setName(String name) {
        this.name = name;
    }

    // Getter and Setter for 'language'
    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    // Getter for 'listofrooms'
    public List<String> getListofrooms() {
        return listofrooms;
    }

    // Setter for 'listofrooms'
    public void setListofrooms(List<String> listofrooms) {
        this.listofrooms = listofrooms;
    }

    // Getter for 'createdTimestamp'
    public LocalDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }

    // Setter for 'createdTimestamp'
    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    @Override
    public String toString() {
        return "FormResult{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", language='" + language + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                '}';
    }
}
