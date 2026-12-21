# Enrollment sequence diagram

```mermaid
sequenceDiagram
    participant C as HTTP client
    participant H as ClientHandler
    participant D as MySQL via JDBC
    C->>H: POST /enroll (student_id, course_id)
    H->>H: Parse both parameters as positive Java integers
    break Either ID missing, malformed or nonpositive
        H-->>C: 400 Bad Request
    end
    alt JDBC connection or SQL operation throws SQLException
        H-->>C: 500 Error (database error)
    else JDBC operations return normally
        H->>D: Look up student by student_id
        D-->>H: Student row or empty result
        break Student missing
            H-->>C: 404 Not Found — Student not found
        end
        Note over H: Enter shared ClientHandler class lock (one JVM)
        H->>D: Look up capacity by course_id
        D-->>H: Course capacity or empty result
        break Course missing
            H-->>C: 404 Not Found — Course not found
        end
        H->>D: Look up enrollment for this student and course
        D-->>H: Enrollment row or empty result
        break Duplicate found
            H-->>C: 409 Conflict
        end
        H->>D: Count enrollment rows for the course
        D-->>H: Count
        break Count at least capacity
            H-->>C: 403 Forbidden
        end
        H->>D: Insert student_id, course_id and CURDATE()
        D-->>H: executeUpdate completes
        Note over H: Leave class lock on return or error
        H-->>C: 200 OK — Enrolled successfully
    end
```
