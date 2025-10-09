package com.example.jwtspringsecurity;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@SpringBootApplication
public class JwtSpringSecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtSpringSecurityApplication.class, args);
        System.out.println("=================================================");
        System.out.println("JWT Spring Security Application Started!");
        System.out.println("Application is running on: http://localhost:8080");
        System.out.println("=================================================");
        System.out.println("Available Endpoints:");
        System.out.println("POST /api/auth/login - Login and get JWT token");
        System.out.println("GET  /api/auth/validate - Validate JWT token");
        System.out.println("GET  /api/public/hello - Public endpoint");
        System.out.println("GET  /api/protected/hello - Protected endpoint");
        System.out.println("GET  /api/protected/user-info - Get user info");
        System.out.println("GET  /api/protected/admin - Admin endpoint");
        System.out.println("=================================================");
        System.out.println("Test Users:");
        System.out.println("Username: user, Password: password");
        System.out.println("Username: admin, Password: admin");
        System.out.println("=================================================");
    }

    // JWT Utility Class
    @Component
    public static class JwtUtil {

        @Value("${jwt.secret:myVerySecretKeyForJWTTokenGenerationAndValidation2024}")
        private String secret;

        @Value("${jwt.expiration:86400000}") // 24 hours in milliseconds
        private Long expiration;

        private SecretKey getSigningKey() {
            return Keys.hmacShaKeyFor(secret.getBytes());
        }

        public String extractUsername(String token) {
            return extractClaim(token, Claims::getSubject);
        }

        public Date extractExpiration(String token) {
            return extractClaim(token, Claims::getExpiration);
        }

        public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        }

        private Claims extractAllClaims(String token) {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }

        private Boolean isTokenExpired(String token) {
            return extractExpiration(token).before(new Date());
        }

        public String generateToken(String username) {
            Map<String, Object> claims = new HashMap<>();
            return createToken(claims, username);
        }

        private String createToken(Map<String, Object> claims, String subject) {
            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(subject)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + expiration))
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
        }

        public Boolean validateToken(String token, String username) {
            try {
                final String extractedUsername = extractUsername(token);
                return (extractedUsername.equals(username) && !isTokenExpired(token));
            } catch (JwtException | IllegalArgumentException e) {
                return false;
            }
        }

        public Boolean validateToken(String token) {
            try {
                extractAllClaims(token);
                return !isTokenExpired(token);
            } catch (JwtException | IllegalArgumentException e) {
                return false;
            }
        }
    }

    // JWT Authentication Filter
    public static class JwtAuthenticationFilter extends OncePerRequestFilter {

        private final JwtUtil jwtUtil;

        public JwtAuthenticationFilter(JwtUtil jwtUtil) {
            this.jwtUtil = jwtUtil;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                      FilterChain filterChain) throws ServletException, IOException {

            final String authorizationHeader = request.getHeader("Authorization");

            String username = null;
            String jwt = null;

            // Check if Authorization header exists and starts with "Bearer "
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                jwt = authorizationHeader.substring(7); // Remove "Bearer " prefix
                try {
                    username = jwtUtil.extractUsername(jwt);
                } catch (Exception e) {
                    logger.error("Error extracting username from JWT token", e);
                }
            }

            // If username is extracted and no authentication is set in SecurityContext
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Validate the token
                if (jwtUtil.validateToken(jwt)) {
                    // Create authentication token with empty authorities for simplicity
                    UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(username, null, new ArrayList<>());

                    // Set authentication details
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set the authentication in SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            // Continue with the filter chain
            filterChain.doFilter(request, response);
        }
    }

    // Security Configuration
    @Configuration
    @EnableWebSecurity
    public static class SecurityConfig extends WebSecurityConfigurerAdapter {

        private final JwtUtil jwtUtil;

        public SecurityConfig(JwtUtil jwtUtil) {
            this.jwtUtil = jwtUtil;
        }

        @Override
        protected void configure(HttpSecurity http) throws Exception {
            http.csrf().disable()
                .authorizeRequests()
                    .antMatchers("/api/auth/**").permitAll()
                    .antMatchers("/api/public/**").permitAll()
                    .antMatchers("/api/protected/**").authenticated()
                    .anyRequest().authenticated()
                .and()
                .sessionManagement()
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS);

            // Add JWT filter before UsernamePasswordAuthenticationFilter
            http.addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);
        }

        @Override
        protected void configure(AuthenticationManagerBuilder auth) throws Exception {
            auth.userDetailsService(userDetailsService()).passwordEncoder(passwordEncoder());
        }

        @Bean
        @Override
        public AuthenticationManager authenticationManagerBean() throws Exception {
            return super.authenticationManagerBean();
        }

        @Bean
        public UserDetailsService userDetailsService() {
            // Create in-memory users for demonstration
            UserDetails user = User.builder()
                    .username("user")
                    .password(passwordEncoder().encode("password"))
                    .roles("USER")
                    .build();

            UserDetails admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder().encode("admin"))
                    .roles("ADMIN")
                    .build();

            return new InMemoryUserDetailsManager(user, admin);
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }
    }

    // DTOs
    public static class LoginRequest {
        private String username;
        private String password;

        public LoginRequest() {}

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class LoginResponse {
        private String token;
        private String type;

        public LoginResponse() {}

        public LoginResponse(String token, String type) {
            this.token = token;
            this.type = type;
        }

        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    // Authentication Controller
    @RestController
    @RequestMapping("/api/auth")
    public static class AuthController {

        @Autowired
        private AuthenticationManager authenticationManager;

        @Autowired
        private JwtUtil jwtUtil;

        @PostMapping("/login")
        public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
            try {
                // Authenticate the user
                Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                    )
                );

                // Generate JWT token
                String token = jwtUtil.generateToken(loginRequest.getUsername());

                // Return the token in response
                return ResponseEntity.ok(new LoginResponse(token, "Bearer"));

            } catch (BadCredentialsException e) {
                return ResponseEntity.badRequest().body("Invalid username or password");
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Authentication failed: " + e.getMessage());
            }
        }

        @GetMapping("/validate")
        public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
            try {
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    if (jwtUtil.validateToken(token)) {
                        String username = jwtUtil.extractUsername(token);
                        return ResponseEntity.ok("Token is valid for user: " + username);
                    }
                }
                return ResponseEntity.badRequest().body("Invalid token");
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Token validation failed: " + e.getMessage());
            }
        }
    }

    // API Controller
    @RestController
    public static class ApiController {

        @GetMapping("/api/public/hello")
        public ResponseEntity<?> publicHello() {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Hello from public endpoint!");
            response.put("timestamp", System.currentTimeMillis());
            response.put("authenticated", false);
            return ResponseEntity.ok(response);
        }

        @GetMapping("/api/protected/hello")
        public ResponseEntity<?> protectedHello() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Hello from protected endpoint!");
            response.put("username", username);
            response.put("timestamp", System.currentTimeMillis());
            response.put("authenticated", true);
            response.put("authorities", authentication.getAuthorities());

            return ResponseEntity.ok(response);
        }

        @GetMapping("/api/protected/user-info")
        public ResponseEntity<?> getUserInfo() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            Map<String, Object> response = new HashMap<>();
            response.put("username", authentication.getName());
            response.put("authorities", authentication.getAuthorities());
            response.put("authenticated", authentication.isAuthenticated());
            response.put("principal", authentication.getPrincipal());

            return ResponseEntity.ok(response);
        }

        @GetMapping("/api/protected/admin")
        public ResponseEntity<?> adminEndpoint() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Hello Admin!");
            response.put("username", authentication.getName());
            response.put("timestamp", System.currentTimeMillis());
            response.put("note", "This endpoint is accessible to all authenticated users in this demo");

            return ResponseEntity.ok(response);
        }
    }
}
