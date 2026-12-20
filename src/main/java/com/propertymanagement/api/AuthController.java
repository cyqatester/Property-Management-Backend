package com.propertymanagement.api;

import com.propertymanagement.security.JwtService;
import com.propertymanagement.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager auth;
    private final JwtService jwt;
    private final UserRepository users;
    private final boolean demoEnabled;
    private final String demoUsername;

    public AuthController(AuthenticationManager auth, JwtService jwt,
            UserRepository users,
            @Value("${app.demo.enabled:false}") boolean demoEnabled,
            @Value("${app.demo.username:demo}") String demoUsername) {
        this.auth = auth;
        this.jwt = jwt;
        this.users = users;
        this.demoEnabled = demoEnabled;
        this.demoUsername = demoUsername;
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record LoginResponse(String accessToken, String tokenType, String username, String role) {
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = auth.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Authenticated user has no assigned role."));
        return ResponseEntity.ok(response(request.username(), role));
    }

    @PostMapping("/demo")
    public ResponseEntity<?> demoLogin() {
        if (!demoEnabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("message", "Demo access is disabled on this server."));
        }
        var demoUser = users.findByUsername(demoUsername).orElse(null);
        if (demoUser == null || !"DEMO".equals(demoUser.getRole())) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("message", "The demo test user is not configured on this server."));
        }
        return ResponseEntity.ok(response(demoUser.getUsername(), demoUser.getRole()));
    }

    private LoginResponse response(String username, String role) {
        return new LoginResponse(jwt.generate(username), "Bearer", username, role);
    }
}
