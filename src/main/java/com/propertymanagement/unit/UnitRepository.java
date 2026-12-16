package com.propertymanagement.unit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UnitRepository extends
        JpaRepository<Unit, Long>,
        JpaSpecificationExecutor<Unit> {

    boolean existsByNameIgnoreCase(String name);

    @Override
    @EntityGraph(attributePaths = "unitType")
    Page<Unit> findAll(
            Specification<Unit> spec,
            Pageable pageable
    );
}

