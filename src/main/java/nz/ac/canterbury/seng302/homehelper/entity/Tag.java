package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.springframework.context.annotation.Primary;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "renovation_tag")
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) //TODO Define limit here
    private String name;

    @ManyToMany
    @JoinTable() //TODO SOMETHING HERE
    private List<RenovationRecord> renovationRecords = new ArrayList<RenovationRecord>();

    public Tag() {}
    public Tag(String name, RenovationRecord renovationRecord) {
        this.name = name;
        this.renovationRecords.add(renovationRecord);
    }

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getName() {return name;}
    public void setName(String name) {this.name = name;}
    public List<RenovationRecord> getRenovationRecords() {return renovationRecords;}
    public void addRenovationRecord(RenovationRecord renovationRecord) {renovationRecords.add(renovationRecord);}
}
