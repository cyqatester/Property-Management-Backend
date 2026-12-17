package com.propertymanagement.unit;

import com.propertymanagement.unittype.UnitType;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "units")
public class Unit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String name;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_type_id", nullable = false)
    private UnitType unitType;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Unit() {
    }

    public Unit(String name, UnitType type) {
        this.name = name;
        this.unitType = type;
    }

    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public UnitType getUnitType() {
        return unitType;
    }

    public void setUnitType(UnitType v) {
        unitType = v;
    }
}
