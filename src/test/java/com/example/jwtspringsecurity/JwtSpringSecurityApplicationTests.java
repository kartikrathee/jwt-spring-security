package com.example.jwtspringsecurity;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureWebMvc
public class JwtSpringSecurityApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtSpringSecurityApplication.JwtUtil jwtUtil;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void contextLoads() {
        assertNotNull(jwtUtil);
    }

    // JWT Utility Tests
    @Test
    void testJwtTokenGeneration() {
        String username = "testuser";
        String token = jwtUtil.generateToken(username);
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(username, jwtUtil.extractUsername(token));
    }

    @Test
    void testJwtTokenValidation() {
        String username = "testuser";
        String token = jwtUtil.generateToken(username);
        
        assertTrue(jwtUtil.validateToken(token));
        assertTrue(jwtUtil.validateToken(token, username));
        assertFalse(jwtUtil.validateToken(token, "wronguser"));
    }

    @Test
    void testJwtTokenExpiration() {
        String username = "testuser";
        String token = jwtUtil.generateToken(username);
        
        assertNotNull(jwtUtil.extractExpiration(token));
        assertTrue(jwtUtil.extractExpiration(token).after(new java.util.Date()));
    }

    @Test
    void testInvalidJwtToken() {
        assertFalse(jwtUtil.validateToken("invalid.token.here"));
        assertFalse(jwtUtil.validateToken(""));
        assertFalse(jwtUtil.validateToken(null));
    }

    // Authentication Controller Tests
    @Test
    void testLoginWithValidCredentials() throws Exception {
        JwtSpringSecurityApplication.LoginRequest loginRequest = 
            new JwtSpringSecurityApplication.LoginRequest("user", "password");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        assertTrue(responseContent.contains("token"));
        assertTrue(responseContent.contains("Bearer"));
    }

    @Test
    void testLoginWithInvalidCredentials() throws Exception {
        JwtSpringSecurityApplication.LoginRequest loginRequest = 
            new JwtSpringSecurityApplication.LoginRequest("user", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid username or password"));
    }

    @Test
    void testLoginWithAdminCredentials() throws Exception {
        JwtSpringSecurityApplication.LoginRequest loginRequest = 
            new JwtSpringSecurityApplication.LoginRequest("admin", "admin");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.type").value("Bearer"));
    }

    @Test
    void testTokenValidationEndpoint() throws Exception {
        // First login to get a token
        JwtSpringSecurityApplication.LoginRequest loginRequest = 
            new JwtSpringSecurityApplication.LoginRequest("user", "password");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String loginResponse = loginResult.getResponse().getContentAsString();
        String token = extractTokenFromResponse(loginResponse);

        // Test token validation
        mockMvc.perform(get("/api/auth/validate")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("Token is valid for user: user"));
    }

    @Test
    void testTokenValidationWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/validate")
                .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid token"));
    }

    // Public Endpoint Tests
    @Test
    void testPublicEndpoint() throws Exception {
        mockMvc.perform(get("/api/public/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello from public endpoint!"))
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // Protected Endpoint Tests
    @Test
    void testProtectedEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/protected/hello"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testProtectedEndpointWithValidToken() throws Exception {
        String token = getValidToken();

        mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello from protected endpoint!"))
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void testProtectedEndpointWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUserInfoEndpointWithValidToken() throws Exception {
        String token = getValidToken();

        mockMvc.perform(get("/api/protected/user-info")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.authorities").exists());
    }

    @Test
    void testAdminEndpointWithValidToken() throws Exception {
        String token = getValidToken();

        mockMvc.perform(get("/api/protected/admin")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello Admin!"))
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // Security Configuration Tests
    @Test
    void testCsrfDisabled() throws Exception {
        // CSRF should be disabled, so POST requests without CSRF token should work
        JwtSpringSecurityApplication.LoginRequest loginRequest = 
            new JwtSpringSecurityApplication.LoginRequest("user", "password");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void testStatelessSessionManagement() throws Exception {
        // Test that sessions are not created
        String token = getValidToken();

        MvcResult result = mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        // Session should not be created
        assertNull(result.getRequest().getSession(false));
    }

    // JWT Filter Tests
    @Test
    void testJwtFilterWithMissingAuthorizationHeader() throws Exception {
        mockMvc.perform(get("/api/protected/hello"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testJwtFilterWithInvalidAuthorizationHeaderFormat() throws Exception {
        mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "InvalidFormat token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testJwtFilterWithValidAuthorizationHeader() throws Exception {
        String token = getValidToken();

        mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    // Integration Tests
    @Test
    void testCompleteAuthenticationFlow() throws Exception {
        // 1. Test public endpoint (no auth required)
        mockMvc.perform(get("/api/public/hello"))
                .andExpect(status().isOk());

        // 2. Test protected endpoint without token (should fail)
        mockMvc.perform(get("/api/protected/hello"))
                .andExpect(status().isForbidden());

        // 3. Login to get token
        JwtSpringSecurityApplication.LoginRequest loginRequest = 
            new JwtSpringSecurityApplication.LoginRequest("user", "password");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String token = extractTokenFromResponse(loginResult.getResponse().getContentAsString());

        // 4. Test protected endpoint with token (should succeed)
        mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"));

        // 5. Validate token
        mockMvc.perform(get("/api/auth/validate")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("Token is valid for user: user"));
    }

    @Test
    void testMultipleUsersAuthentication() throws Exception {
        // Test user authentication
        JwtSpringSecurityApplication.LoginRequest userLogin = 
            new JwtSpringSecurityApplication.LoginRequest("user", "password");

        MvcResult userResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userLogin)))
                .andExpect(status().isOk())
                .andReturn();

        String userToken = extractTokenFromResponse(userResult.getResponse().getContentAsString());

        // Test admin authentication
        JwtSpringSecurityApplication.LoginRequest adminLogin = 
            new JwtSpringSecurityApplication.LoginRequest("admin", "admin");

        MvcResult adminResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andReturn();

        String adminToken = extractTokenFromResponse(adminResult.getResponse().getContentAsString());

        // Test both tokens work for protected endpoints
        mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"));

        mockMvc.perform(get("/api/protected/hello")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    // Helper Methods
    private String getValidToken() throws Exception {
        JwtSpringSecurityApplication.LoginRequest loginRequest = 
            new JwtSpringSecurityApplication.LoginRequest("user", "password");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        return extractTokenFromResponse(result.getResponse().getContentAsString());
    }

    private String extractTokenFromResponse(String response) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JwtSpringSecurityApplication.LoginResponse loginResponse = 
                mapper.readValue(response, JwtSpringSecurityApplication.LoginResponse.class);
            return loginResponse.getToken();
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract token from response", e);
        }
    }
}
