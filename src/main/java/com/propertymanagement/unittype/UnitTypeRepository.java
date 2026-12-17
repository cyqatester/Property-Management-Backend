package com.propertymanagement.unittype;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UnitTypeRepository extends JpaRepository<UnitType, Long>, JpaSpecificationExecutor<UnitType> {
    boolean existsByNameIgnoreCase(String name);
}
