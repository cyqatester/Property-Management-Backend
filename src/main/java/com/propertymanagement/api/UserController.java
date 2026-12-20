package com.propertymanagement.api;

import com.propertymanagement.user.*;
import com.propertymanagement.common.PageResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserController(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public record UserRequest(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Size(max = 80) String username, @Size(min = 12, max = 100) String password) {
    }

    public record UserView(Long id, String firstName, String lastName, String username, String role, boolean superAdmin) {
    }

    private UserView view(AppUser u) {
        return new UserView(u.getId(), u.getFirstName(), u.getLastName(), u.getUsername(), u.getRole(),
                u.isSuperAdmin());
    }

    @GetMapping
    public PageResponse<UserView> list(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        var p = repo.findAll((Specification<AppUser>) (r, q, b) -> {
            String s = "%" + search.toLowerCase() + "%";
            return b.or(b.like(b.lower(r.get("firstName")), s), b.like(b.lower(r.get("lastName")), s),
                    b.like(b.lower(r.get("username")), s));
        }, PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by("id").descending()));
        return PageResponse.of(p.map(this::view));
    }

    @PostMapping
    public UserView create(@Valid @RequestBody UserRequest r) {
        if (r.password() == null || r.password().length() < 12)
            throw new IllegalArgumentException("Password must contain at least 12 characters.");
        if (repo.existsByUsername(r.username()))
            throw new IllegalArgumentException("Username already exists.");
        return view(
                repo.save(new AppUser(r.firstName(), r.lastName(), r.username(), encoder.encode(r.password()), false)));
    }

    @PutMapping("/{id}")
    public UserView update(@PathVariable Long id, @Valid @RequestBody UserRequest r) {
        var u = repo.findById(id).orElseThrow(() -> new NoSuchElementException("User not found."));
        if (u.isSuperAdmin())
            throw new IllegalArgumentException("Super admin cannot be modified by another admin.");
        repo.findByUsername(r.username()).filter(x -> !x.getId().equals(id)).ifPresent(x -> {
            throw new IllegalArgumentException("Username already exists.");
        });
        u.setFirstName(r.firstName());
        u.setLastName(r.lastName());
        u.setUsername(r.username());
        if (r.password() != null && !r.password().isBlank())
            u.setPasswordHash(encoder.encode(r.password()));
        return view(repo.save(u));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        var u = repo.findById(id).orElseThrow(() -> new NoSuchElementException("User not found."));
        if (u.isSuperAdmin())
            throw new IllegalArgumentException("Super admin cannot be deleted.");
        repo.delete(u);
    }
}
