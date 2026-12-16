package com.propertymanagement.resident;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ResidentRepository extends
        JpaRepository<Resident, Long>,
        JpaSpecificationExecutor<Resident> {

    boolean existsByEmailIgnoreCase(String email);

    @Override
    @EntityGraph(attributePaths = "unit")
    Page<Resident> findAll(
            Specification<Resident> spec,
            Pageable pageable
    );
}

