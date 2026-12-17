package com.propertymanagement.api;

import com.propertymanagement.resident.*;
import com.propertymanagement.unit.*;
import com.propertymanagement.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/residents")
@SecurityRequirement(name = "bearerAuth")
public class ResidentController {
    private final ResidentRepository repo;
    private final UnitRepository units;

    public ResidentController(ResidentRepository r, UnitRepository u) {
        repo = r;
        units = u;
    }

    public record Request(@NotBlank String firstName, @NotBlank String lastName, @NotBlank String contactNo,
            @NotBlank @Email String email, Long unitId) {
    }

    public record View(Long id, String firstName, String lastName, String contactNo, String email, Long unitId,
            String unitName) {
    }

    private View view(Resident r) {
        return new View(r.getId(), r.getFirstName(), r.getLastName(), r.getContactNo(), r.getEmail(),
                r.getUnit() == null ? null : r.getUnit().getId(), r.getUnit() == null ? null : r.getUnit().getName());
    }

    @GetMapping
    public PageResponse<View> list(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        String s = "%" + search.toLowerCase() + "%";
        var p = repo
                .findAll(
                        (Specification<Resident>) (r, q, b) -> b.or(b.like(b.lower(r.get("firstName")), s),
                                b.like(b.lower(r.get("lastName")), s), b.like(b.lower(r.get("email")), s),
                                b.like(b.lower(r.get("contactNo")), s),
                                b.like(b.lower(r.join("unit", jakarta.persistence.criteria.JoinType.LEFT).get("name")),
                                        s)),
                        PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100),
                                Sort.by("lastName", "firstName")));
        return PageResponse.of(p.map(this::view));
    }

    @PostMapping
    public View create(@Valid @RequestBody Request r) {
        if (repo.existsByEmailIgnoreCase(r.email()))
            throw new IllegalArgumentException("Email already exists.");
        return view(repo.save(new Resident(r.firstName().trim(), r.lastName().trim(), r.contactNo().trim(),
                r.email().trim().toLowerCase(), findUnit(r.unitId()))));
    }

    @PutMapping("/{id}")
    @Transactional
    @Operation(requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Provide all required resident fields. Set unitId to an existing unit ID, or null if unassigned.",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Request.class),
                    examples = @ExampleObject(
                            name = "Resident update",
                            value = """
                                    {
                                      "firstName": "Alex",
                                      "lastName": "Smith",
                                      "contactNo": "09171234567",
                                      "email": "alex@example.com",
                                      "unitId": 1
                                    }
                                    """))))
    public View update(@PathVariable Long id, @Valid @RequestBody Request r) {
        var x = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Resident not found."));
        repo.findAll().stream().filter(v -> v.getEmail().equalsIgnoreCase(r.email()) && !v.getId().equals(id)).findAny()
                .ifPresent(v -> {
                    throw new IllegalArgumentException("Email already exists.");
                });
        x.setFirstName(r.firstName().trim());
        x.setLastName(r.lastName().trim());
        x.setContactNo(r.contactNo().trim());
        x.setEmail(r.email().trim().toLowerCase());
        x.setUnit(findUnit(r.unitId()));
        return view(repo.save(x));
    }

    private Unit findUnit(Long id) {
        if (id == null)
            return null;
        return units.findById(id).orElseThrow(() -> new NoSuchElementException("Unit not found."));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.delete(repo.findById(id).orElseThrow(() -> new NoSuchElementException("Resident not found.")));
    }
}
