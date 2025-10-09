# JWT Spring Security Test Requests

This file contains sample requests to test the JWT authentication functionality.

## 1. Test Public Endpoint (No Authentication Required)

```bash
curl -X GET http://localhost:8080/api/public/hello
```

Expected Response:

```json
{
  "message": "Hello from public endpoint!",
  "timestamp": 1692123456789,
  "authenticated": false
}
```

## 2. Login and Get JWT Token

### Login with user credentials:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user",
    "password": "password"
  }'
```

### Login with admin credentials:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin"
  }'
```

Expected Response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNjkyMTIzNDU2LCJleHAiOjE2OTIyMDk4NTZ9.example",
  "type": "Bearer"
}
```

## 3. Test Protected Endpoints (Authentication Required)

**Note:** Replace `YOUR_JWT_TOKEN` with the actual token received from login.

### Test Protected Hello Endpoint:

```bash
curl -X GET http://localhost:8080/api/protected/hello \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Test User Info Endpoint:

```bash
curl -X GET http://localhost:8080/api/protected/user-info \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Test Admin Endpoint:

```bash
curl -X GET http://localhost:8080/api/protected/admin \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 4. Validate JWT Token

```bash
curl -X GET http://localhost:8080/api/auth/validate \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 5. Test Without Token (Should Fail)

```bash
curl -X GET http://localhost:8080/api/protected/hello
```

Expected Response: 403 Forbidden

## 6. Test with Invalid Token (Should Fail)

```bash
curl -X GET http://localhost:8080/api/protected/hello \
  -H "Authorization: Bearer invalid.token.here"
```

Expected Response: 403 Forbidden

## Complete Test Flow Example

1. **Start the application:**

   ```bash
   mvn spring-boot:run
   ```

2. **Test public endpoint:**

   ```bash
   curl -X GET http://localhost:8080/api/public/hello
   ```

3. **Login to get token:**

   ```bash
   TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username": "user", "password": "password"}' | \
     grep -o '"token":"[^"]*' | grep -o '[^"]*$')
   ```

4. **Use token to access protected endpoint:**
   ```bash
   curl -X GET http://localhost:8080/api/protected/hello \
     -H "Authorization: Bearer $TOKEN"
   ```

## Postman Collection Alternative

You can also import these requests into Postman:

1. Create a new collection
2. Add the requests above
3. Set up environment variables for base URL and token
4. Use the token from login response in subsequent requests
