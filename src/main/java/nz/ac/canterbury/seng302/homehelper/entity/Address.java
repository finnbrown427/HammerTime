package nz.ac.canterbury.seng302.homehelper.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;

@Entity
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false, length = ValidationLimits.MAX_STREET_ADDRESS_LENGTH)
    private String streetAddress;

    @Column(nullable = true)
    private String suburb;

    @Column (nullable = false)
    private String city;

    @Column (nullable = false)
    private String country;

    @Column (nullable = false)
    private String postcode;

    @OneToOne(mappedBy = "address")
    @JsonIgnore
    private Account account;

    @OneToOne(mappedBy = "address")
    private RenovationRecord renovationRecord;

    protected Address() {
        //JPA empty constructor
    }

    public Address(String streetAddress, String suburb, String city, String country, String postcode) {
        this.streetAddress = streetAddress;
        this.suburb = suburb;
        this.city = city;
        this.country = country;
        this.postcode = postcode;
    }

    public Long getId() {return id;}

    public void setId(Long id) {
        this.id = id;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public String getSuburb() {
        return suburb;
    }

    public void setSuburb(String suburb) {
        this.suburb = suburb;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public RenovationRecord getRenovationRecord() {
        return renovationRecord;
    }

    public void setRenovationRecord(RenovationRecord renovationRecord) {
        this.renovationRecord = renovationRecord;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }


    @Override
    public String toString() {
        return "Address{" + streetAddress;
    }
}

