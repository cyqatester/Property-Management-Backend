// package com.propertymanagement.security;

// import jakarta.servlet.*;
// import jakarta.servlet.http.*;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.userdetails.UserDetailsService;
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;
// import org.springframework.web.filter.OncePerRequestFilter;
// import java.io.IOException;

// @Component
// public class JwtAuthFilter extends OncePerRequestFilter {
//     private final JwtService jwt;
//     private final UserDetailsService users;

//     public JwtAuthFilter(JwtService jwt, UserDetailsService users) {
//         this.jwt = jwt;
//         this.users = users;
//     }

//     @Override
//     protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
//             throws ServletException, IOException {
//         String h = req.getHeader("Authorization");
//         if (h != null && h.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {
//             String token = h.substring(7);
//             if (jwt.valid(token)) {
//                 var details = users.loadUserByUsername(jwt.username(token));
//                 var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
//                 auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
//                 SecurityContextHolder.getContext().setAuthentication(auth);
//             }
//         }
//         chain.doFilter(req, res);
//     }
// }


package com.propertymanagement.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtService jwt;
    private final UserDetailsService users;

    public JwtAuthFilter(JwtService jwt, UserDetailsService users) {
        this.jwt = jwt;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest req,
            HttpServletResponse res,
            FilterChain chain
    ) throws ServletException, IOException {

        String header = req.getHeader("Authorization");

        log.info("JWT filter invoked: {}", req.getRequestURI());

        if (header == null || !header.startsWith("Bearer ")) {
            log.warn("Authorization header missing or invalid.");
            chain.doFilter(req, res);
            return;
        }

        String token = header.substring(7);

        try {
            boolean valid = jwt.valid(token);
            log.info("JWT valid: {}", valid);

            if (valid) {
                String username = jwt.username(token);
                log.info("JWT username: {}", username);

                var details = users.loadUserByUsername(username);

                var authentication =
                        new UsernamePasswordAuthenticationToken(
                                details,
                                null,
                                details.getAuthorities()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(req)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                log.info("Authentication established for: {}", username);
            }

        } catch (Exception e) {
            log.error("JWT authentication failed: {}", e.getMessage(), e);
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(req, res);
    }
}
