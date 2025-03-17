package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * User class that connects to a custom authenticator
 * Taken from public seng resource basic security example - Morgan English 2023
 *
 */
@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String fname;

    @Column(nullable = true)
    private String lname;

    @Column
    private LocalDateTime createdTimestamp;

    @Column(nullable = false)
    private String password;  //TODO NEED TO ADD PASSWORD HASHING

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id")
    private List<Authority> accountRoles;

    @Column
    private String profilePicture;

    private final String DEFAULT_PROFILE_PICTURE_PATH = "src/main/resources/static/images/add_profile_image.png";

    protected Account() {
        // JPA empty constructor
    }

    public Account(String email, String fname, String lname, String password) {
        this.email = email;
        this.fname = fname;
        this.lname = lname;
        this.password = password;
        try {
            this.profilePicture = encodedDefaultImage();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String encodedDefaultImage() throws IOException {
//        String image = Objects.requireNonNull(getClass().getResource("/static/images/add_profile_picture.png")).getPath();
        File imageFile = new File(DEFAULT_PROFILE_PICTURE_PATH);
        byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
        return Base64.encodeBase64String(imageBytes);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setFName(String fname) {
        this.fname = fname;
    }

    public String getFName() {
        return fname;
    }

    public String getLName() {return lname; }

    public void setLName(String lname) {this.lname = lname;}

    public LocalDate getCreatedTimestamp() {
        return createdTimestamp.toLocalDate();
    }

    public LocalDateTime getCreatedTimestampAsLocalDateTime() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public String getProfilePicture() { return profilePicture; }

    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", name='" + fname + " " + lname + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                '}';
    }

    public void grantAuthority(String authority) {
        if ( accountRoles == null ) {
            accountRoles = new ArrayList<>();
        }
        accountRoles.add(new Authority(authority));

    }

    public void grantAuthorities(List<String> roles) {
        if ( accountRoles == null ) {
            accountRoles = new ArrayList<>();
        }
        for (String s: roles) {
            accountRoles.add(new Authority(s));
        }
    }

    public List<GrantedAuthority> getAuthorities(){
        List<GrantedAuthority> authorities = new ArrayList<>();
        this.accountRoles.forEach(authority -> authorities.add(new SimpleGrantedAuthority(authority.getRole())));
        return authorities;
    }

}

