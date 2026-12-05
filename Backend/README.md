# UI Escape Backend

UI Escape Backend is a Spring Boot REST API developed for UI Escape, a 2D adventure and exploration game built with Java and LibGDX.

The backend manages player accounts and persistent level progression.

## Technology Stack

- Java 17
- Spring Boot 4.1.3
- Gradle (Groovy)
- Spring Data JPA
- Hibernate
- H2 File Database
- BCrypt Password Hashing
- PostgreSQL (optional cloud profile)

## Features

- Backend health check
- User registration
- User login
- Persistent player progress
- Retrieval of player progress
- Input validation
- Standardized JSON error responses

## Project Structure

- `controller/`: Handles HTTP requests and responses.
- `model/`: Defines database entities.
- `repository/`: Handles database access.
- `service/`: Implements business logic and validation.
- `resources/`: Stores application configuration.

## Requirements

- JDK 17
- Internet connection for the initial Gradle dependency download
- IntelliJ IDEA (recommended)
- Postman (optional, for API testing)

## Running the Backend with IntelliJ IDEA

1. Clone the Project-OOP repository.
2. Open the Backend directory in IntelliJ IDEA.
3. Set the Project SDK and Gradle JVM to Java 17.
4. Wait for Gradle synchronization.
5. Open BackendApplication.java.
6. Run the main method.

The backend runs locally at:

`http://localhost:8080`

## Running the Backend with Gradle

Open a terminal in the Backend directory.

Windows:

`.\gradlew.bat bootRun`

Linux or macOS:

`./gradlew bootRun`

## Health Check

Open the following URL in a browser:

http://localhost:8080/api/health

Expected response:

`{"status":"ok"}`

## Database

The default database is H2 in file mode.

Player account and progress data are stored in:

`data/uiescape.mv.db`

The database file is excluded from Git.

Data persists after the backend is stopped or restarted.

Run the application from the Backend directory to ensure that the same database file is used.

## User Data

Each user contains:

- id: UUID
- username: unique string
- passwordHash: BCrypt hash
- highestLevel: integer
- createdAt: timestamp

Passwords are hashed using BCrypt and are never included in API responses.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/health | Check backend availability |
| POST | /api/register | Register a new player |
| POST | /api/login | Authenticate a player |
| GET | /api/progress/{userId} | Retrieve player progress |
| POST | /api/progress | Update player progress |

All POST requests use `Content-Type: application/json`.

## Progress Rules

- UI Escape contains three levels.
- A newly registered user starts with highestLevel = 0.
- Valid completed levels range from 1 to 3.
- highestLevel represents the highest successfully completed level.
- Player progress can increase but cannot decrease.
- Replaying an earlier level does not reduce saved progress.

## Error Responses

API application errors use the following JSON format:

`{"error":"Error message"}`

Common HTTP status codes:

- 200: Request successful
- 201: Account created
- 400: Invalid input
- 401: Invalid login credentials
- 404: User or endpoint not found
- 409: Username already exists
- 500: Internal server error

## Building the JAR

From the Backend directory, run:

`.\gradlew.bat clean test bootJar`

The executable JAR is generated at:

`build/libs/backend.jar`

To run the JAR:

`java -jar build/libs/backend.jar`

## Optional Cloud Profile

The application supports PostgreSQL through the cloud Spring profile.

Configure the following environment variables privately:

- SPRING_PROFILES_ACTIVE=cloud
- SPRING_DATASOURCE_URL
- SPRING_DATASOURCE_USERNAME
- SPRING_DATASOURCE_PASSWORD

Database credentials must never be committed to the repository.

## Offline Mode

UI Escape remains playable when the backend is unavailable.

Backend connectivity is required for account registration, account login, and server-side progress persistence.

The frontend is responsible for handling offline gameplay and any local progress storage.

## Security and Limitations

The backend is designed for local academic demonstration.

Passwords use BCrypt hashing. However, the current implementation does not use token-based authorization for progress requests and must not be exposed publicly with real user data.

## Backend Contributors

- Farrasah: Project initialization, database configuration, health endpoint, registration, login, and password hashing.
- Diva: Progress system, API testing, documentation, and backend demonstration preparation.