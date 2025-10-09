# Spring Boot JWT Authentication Application

This is a complete Spring Boot application demonstrating JWT-based authentication for REST endpoints.

## Features

- JWT token generation and validation
- Spring Security configuration with stateless session management
- Custom JWT authentication filter
- Protected REST endpoints
- User authentication endpoints
- Complete runnable Spring Boot application

## How to Run

1. Navigate to the project directory
2. Run: `mvn spring-boot:run`
3. The application will start on `http://localhost:8080`

## API Endpoints

- POST `/api/auth/login` - Login and get JWT token
- GET `/api/protected/hello` - Protected endpoint (requires JWT token)
- GET `/api/public/hello` - Public endpoint (no authentication required)

## Testing

Use the provided test requests to verify JWT authentication functionality.
