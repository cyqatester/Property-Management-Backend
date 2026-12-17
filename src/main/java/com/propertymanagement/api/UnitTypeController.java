package com.propertymanagement.api;

import com.propertymanagement.unittype.*;
import com.propertymanagement.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/unit-types")
@SecurityRequirement(name = "bearerAuth")
public class UnitTypeController {
    private final UnitTypeRepository repo;

    public UnitTypeController(UnitTypeRepository repo) {
        this.repo = repo;
    }

    public record Request(@NotBlank String name) {
    }

    public record View(Long id, String name) {
    }

    private View view(UnitType t) {
        return new View(t.getId(), t.getName());
    }

    @GetMapping
    public PageResponse<View> list(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        var p = repo.findAll(
                (Specification<UnitType>) (r, q, b) -> b.like(b.lower(r.get("name")), "%" + search.toLowerCase() + "%"),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by("name")));
        return PageResponse.of(p.map(this::view));
    }

    @GetMapping("/options")
    public List<View> options() {
        return repo.findAll(Sort.by("name")).stream().map(this::view).toList();
    }

    @PostMapping
    public View create(@Valid @RequestBody Request r) {
        if (repo.existsByNameIgnoreCase(r.name()))
            throw new IllegalArgumentException("Unit type already exists.");
        return view(repo.save(new UnitType(r.name().trim())));
    }

    @PutMapping("/{id}")
    public View update(@PathVariable Long id, @Valid @RequestBody Request r) {
        var t = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Unit type not found."));
        t.setName(r.name().trim());
        return view(repo.save(t));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.delete(repo.findById(id).orElseThrow(() -> new NoSuchElementException("Unit type not found.")));
    }
}
