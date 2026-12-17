package com.propertymanagement.api;

import com.propertymanagement.unit.*;
import com.propertymanagement.unittype.*;
import com.propertymanagement.resident.*;
import com.propertymanagement.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/units")
@SecurityRequirement(name = "bearerAuth")
public class UnitController {
    private final UnitRepository units;
    private final UnitTypeRepository types;
    private final ResidentRepository residents;

    public UnitController(UnitRepository u, UnitTypeRepository t, ResidentRepository r) {
        units = u;
        types = t;
        residents = r;
    }

    public record Request(@NotBlank String name, @jakarta.validation.constraints.NotNull Long unitTypeId) {
    }

    public record View(Long id, String name, Long unitTypeId, String unitType, String owner) {
    }

    private View view(Unit u) {
        String owner = residents.findAll().stream()
                .filter(r -> r.getUnit() != null && r.getUnit().getId().equals(u.getId()))
                .map(r -> r.getFirstName() + " " + r.getLastName()).findFirst().orElse(null);
        return new View(u.getId(), u.getName(), u.getUnitType().getId(), u.getUnitType().getName(), owner);
    }

    @GetMapping
    public PageResponse<View> list(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        var p = units.findAll(
                (Specification<Unit>) (r, q, b) -> b.or(
                        b.like(b.lower(r.get("name")), "%" + search.toLowerCase() + "%"),
                        b.like(b.lower(r.join("unitType").get("name")), "%" + search.toLowerCase() + "%")),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by("name")));
        return PageResponse.of(p.map(this::view));
    }

    @GetMapping("/options")
    public List<Map<String, Object>> options(@RequestParam(defaultValue = "") String search) {
        return units.findAll(
                (Specification<Unit>) (r, q, b) -> b.like(b.lower(r.get("name")), "%" + search.toLowerCase() + "%"),
                Sort.by("name")).stream().map(u -> Map.<String, Object>of("id", u.getId(), "name", u.getName()))
                .toList();
    }

    @PostMapping
    public View create(@Valid @RequestBody Request r) {
        if (units.existsByNameIgnoreCase(r.name()))
            throw new IllegalArgumentException("Unit name already exists.");
        var t = types.findById(r.unitTypeId()).orElseThrow(() -> new NoSuchElementException("Unit type not found."));
        return view(units.save(new Unit(r.name().trim(), t)));
    }

    @PutMapping("/{id}")
    @Transactional
    @Operation(requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Provide the unit name and the ID of an existing unit type.",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Request.class),
                    examples = @ExampleObject(
                            name = "Unit update",
                            value = """
                                    {
                                      "name": "101",
                                      "unitTypeId": 1
                                    }
                                    """))))
    public View update(@PathVariable Long id, @Valid @RequestBody Request r) {
        var u = units.findById(id).orElseThrow(() -> new NoSuchElementException("Unit not found."));
        var t = types.findById(r.unitTypeId()).orElseThrow(() -> new NoSuchElementException("Unit type not found."));
        u.setName(r.name().trim());
        u.setUnitType(t);
        return view(units.save(u));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        units.delete(units.findById(id).orElseThrow(() -> new NoSuchElementException("Unit not found.")));
    }
}
