package nz.ac.canterbury.seng302.homehelper.entity;


import jakarta.persistence.*;

import java.util.List;

/**
 * Entity class reflecting an entry of stream title, description and genre
 * along with its relevant links to records and users
 */
@Entity
public class Stream {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stream_id")
    private Long id;

    @Column(nullable = false)
    private String streamTitle;

    @Column(nullable = false)
    private String streamDescription;

    @Column(nullable = false)
    private String streamGenre;

    @ManyToOne
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;


    /**
     * JPA required no-args constructor
     */
    public Stream() {}

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
