# Bulk User Import – Backend (Kotlin + Spring Boot)

It provides:
- An HTTP endpoint to upload a CSV file with users
- An event-driven processing flow that imports users asynchronously
- A simple in-memory user store
- A REST endpoint to fetch the imported users

---

## Tech Stack

- Kotlin
- Spring Boot (Web)
- Gradle (using the Gradle wrapper)
- In-memory event bus (custom pub/sub)
- In-memory user repository (no external DB)

---

## Prerequisites

- **Java**: 17 or later  
- **Gradle**: Not required (Gradle wrapper included)

---

## How to Build

From the backend project root (folder containing `build.gradle.kts`):

```bash
# Windows
gradlew.bat build

# macOS / Linux
./gradlew build
```

This compiles the project.

---

## How to Run

```bash
# Windows
gradlew.bat bootRun

# macOS / Linux
./gradlew bootRun
```

The backend runs at:

- **http://localhost:8080**

---

## REST Endpoints

### 1. Upload CSV

- **POST /api/upload**
- Accepts `multipart/form-data`
- Field name: **file**

Example:

```bash
curl -F "file=@users.csv" http://localhost:8080/api/upload
```

Example response:

```json
{
  "message": "File uploaded successfully, processing started",
  "path": "C:\\...\\uploads\\<generated-file>.csv"
}
```

---

### 2. List Imported Users

- **GET /api/users**

Example:

```bash
curl http://localhost:8080/api/users
```

Example response:

```json
[
  {
    "id": "1",
    "firstName": "Pranav",
    "lastName": "Gohil",
    "email": "pranav@example.com"
  }
]
```

---

## Example CSV Format

```csv
id,firstName,lastName,email
1,Pranav,Gohil,pranav@example.com
2,Alice,Smith,alice@example.com
3,Bob,Jones,bob@example.com
```

- Header is required.
- Invalid rows are skipped.

---

## Architecture Overview

### 1. File Upload Flow

1. User uploads CSV via `POST /api/upload`.
2. File is saved to `uploads/` directory.
3. A `FileUploadedEvent` is published using the in-memory EventBus.
4. The API returns immediately (processing happens asynchronously).

---

### 2. Event Bus (Pub/Sub Architecture)

The backend includes a lightweight in-memory event bus:

```kotlin
interface EventBus {
    fun publish(event: FileUploadedEvent)
    fun subscribe(consumer: (FileUploadedEvent) -> Unit)
}
```

**InMemoryEventBus features:**
- `LinkedBlockingQueue` for event storage
- Background dispatcher thread
- Thread-safe list of subscribers
- Mimics Kafka/RabbitMQ patterns without external tools

---

### 3. CSV Processing Service

`CsvProcessingService` subscribes to file upload events.

For each event:

- Opens the CSV file
- Skips the header
- Parses each row
- Creates `User` objects
- Saves them via `UserRepository`
- Logs invalid rows but continues

This ensures:
- Fast upload response
- Background processing
- Robustness to malformed lines

---

## User Storage

`UserRepository` abstraction:

```kotlin
interface UserRepository {
    fun save(user: User)
    fun findAll(): List<User>
}
```

Implementation:

- `InMemoryUserRepository`
- Uses `CopyOnWriteArrayList`
- No external database required

---