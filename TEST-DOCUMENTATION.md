# JWT Spring Security Application - Test Suite Documentation

This document describes the comprehensive test suite for the JWT Spring Security Application.

## Test Structure

The test suite consists of two main test classes:

### 1. JwtSpringSecurityApplicationTests.java

**Integration and End-to-End Tests**

This class contains comprehensive integration tests that verify the entire application functionality:

#### Test Categories:

**Context and Setup Tests:**

- `contextLoads()` - Verifies Spring context loads properly and beans are available

**JWT Utility Tests:**

- `testJwtTokenGeneration()` - Tests JWT token creation and username extraction
- `testJwtTokenValidation()` - Tests token validation with correct and incorrect usernames
- `testJwtTokenExpiration()` - Verifies token expiration dates are set correctly
- `testInvalidJwtToken()` - Tests handling of invalid, empty, and null tokens

**Authentication Controller Tests:**

- `testLoginWithValidCredentials()` - Tests successful login with user/password
- `testLoginWithInvalidCredentials()` - Tests failed login with wrong password
- `testLoginWithAdminCredentials()` - Tests admin user authentication
- `testTokenValidationEndpoint()` - Tests the /api/auth/validate endpoint
- `testTokenValidationWithInvalidToken()` - Tests validation endpoint with invalid tokens

**Public Endpoint Tests:**

- `testPublicEndpoint()` - Tests /api/public/hello endpoint (no authentication required)

**Protected Endpoint Tests:**

- `testProtectedEndpointWithoutToken()` - Tests access denial without JWT token
- `testProtectedEndpointWithValidToken()` - Tests successful access with valid JWT token
- `testProtectedEndpointWithInvalidToken()` - Tests access denial with invalid token
- `testUserInfoEndpointWithValidToken()` - Tests /api/protected/user-info endpoint
- `testAdminEndpointWithValidToken()` - Tests /api/protected/admin endpoint

**Security Configuration Tests:**

- `testCsrfDisabled()` - Verifies CSRF protection is disabled
- `testStatelessSessionManagement()` - Verifies no HTTP sessions are created

**JWT Filter Tests:**

- `testJwtFilterWithMissingAuthorizationHeader()` - Tests filter behavior without Authorization header
- `testJwtFilterWithInvalidAuthorizationHeaderFormat()` - Tests filter with malformed Authorization header
- `testJwtFilterWithValidAuthorizationHeader()` - Tests filter with proper Bearer token

**Integration Tests:**

- `testCompleteAuthenticationFlow()` - End-to-end test of the complete authentication workflow
- `testMultipleUsersAuthentication()` - Tests authentication for both user and admin accounts

#### Test Categories:

**Basic JWT Operations:**

- `testTokenGeneration()` - Tests JWT token structure and format
- `testUsernameExtraction()` - Tests extracting username from tokens
- `testTokenExpiration()` - Tests token expiration time calculation
- `testTokenValidation()` - Tests basic token validation

**Edge Cases and Error Handling:**

- `testTokenValidationWithWrongUsername()` - Tests validation with incorrect username
- `testInvalidTokenValidation()` - Tests various invalid token formats
- `testTokenValidationWithMalformedToken()` - Tests malformed token handling

**Advanced Scenarios:**

- `testMultipleTokenGeneration()` - Tests generating tokens for different users
- `testTokenConsistency()` - Tests that different tokens for same user work correctly
- `testTokenWithSpecialCharacters()` - Tests usernames with special characters
- `testTokenWithLongUsername()` - Tests very long usernames
- `testTokenWithEmptyUsername()` - Tests empty username handling
- `testTokenStructure()` - Tests JWT token structure (header.payload.signature)

## Test Coverage

The test suite provides comprehensive coverage of:

### Functional Areas:

- ✅ JWT token generation and validation
- ✅ User authentication (login/logout)
- ✅ Authorization (protected endpoints)
- ✅ Security configuration (CSRF, sessions)
- ✅ Error handling and edge cases
- ✅ Integration between all components

### Security Aspects:

- ✅ Token-based authentication
- ✅ Bearer token parsing
- ✅ Invalid token rejection
- ✅ Stateless session management
- ✅ CSRF protection disabled
- ✅ Authorization header validation

### API Endpoints:

- ✅ POST /api/auth/login
- ✅ GET /api/auth/validate
- ✅ GET /api/public/hello
- ✅ GET /api/protected/hello
- ✅ GET /api/protected/user-info
- ✅ GET /api/protected/admin

## Running the Tests

### Run All Tests:

```bash
mvn test
```

### Run Specific Test Class:

```bash
mvn test -Dtest=JwtSpringSecurityApplicationTests
```

### Run Specific Test Method:

```bash
mvn test -Dtest=JwtSpringSecurityApplicationTests#testCompleteAuthenticationFlow
```

## Test Data

### Test Users:

- **Username:** `user`, **Password:** `password`, **Role:** USER
- **Username:** `admin`, **Password:** `admin`, **Role:** ADMIN

### Test Scenarios:

- Valid authentication flows
- Invalid credentials
- Missing/malformed tokens
- Token expiration
- Multiple user authentication
- Cross-user token validation

## Expected Test Results

All tests should pass, demonstrating:

1. **JWT Implementation Works Correctly:**

   - Tokens are generated with proper structure
   - Tokens can be validated and parsed
   - Username extraction works properly
   - Expiration times are set correctly

2. **Security Configuration is Proper:**

   - Protected endpoints require authentication
   - Public endpoints are accessible
   - Invalid tokens are rejected
   - Sessions are stateless

3. **Integration is Seamless:**
   - All components work together
   - Authentication flow is complete
   - Error handling is comprehensive

## Troubleshooting

If tests fail, check:

1. **Application Properties:** Ensure JWT secret and expiration are configured
2. **Dependencies:** Verify all required dependencies are in pom.xml
3. **Spring Context:** Check that all beans are properly configured
4. **Security Configuration:** Ensure security rules are correctly set up

## Test Maintenance

When modifying the application:

1. **Update Tests:** Modify tests to reflect new functionality
2. **Add New Tests:** Create tests for new features
3. **Verify Coverage:** Ensure all code paths are tested
4. **Run Full Suite:** Always run complete test suite before deployment

This comprehensive test suite ensures the JWT Spring Security Application is robust, secure, and functions correctly in all scenarios.
