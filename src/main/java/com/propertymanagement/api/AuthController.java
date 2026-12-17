package com.propertymanagement.api;

import com.propertymanagement.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager auth;
    private final JwtService jwt;

    public AuthController(AuthenticationManager auth, JwtService jwt) {
        this.auth = auth;
        this.jwt = jwt;
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        auth.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        return ResponseEntity.ok(Map.of("accessToken", jwt.generate(request.username()), "tokenType", "Bearer"));
    }
}
