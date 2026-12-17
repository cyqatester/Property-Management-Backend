package com.propertymanagement.resident;

import com.propertymanagement.unit.Unit;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "residents")
public class Resident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "first_name", nullable = false)
    private String firstName;
    @Column(name = "last_name", nullable = false)
    private String lastName;
    @Column(name = "contact_no", nullable = false, length = 40)
    private String contactNo;
    @Column(nullable = false, unique = true, length = 254)
    private String email;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private Unit unit;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Resident() {
    }

    public Resident(String first, String last, String contact, String email, Unit unit) {
        this.firstName = first;
        this.lastName = last;
        this.contactNo = contact;
        this.email = email;
        this.unit = unit;
    }

    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String v) {
        firstName = v;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String v) {
        lastName = v;
    }

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String v) {
        contactNo = v;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        email = v;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit v) {
        unit = v;
    }
}
