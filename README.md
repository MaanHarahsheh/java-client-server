# Java Client-Server Course Registration

A four-phase Java project that follows a request from a console client to a TCP server, then through an HTTP handler and into a MySQL database. In the final phase, a user can browse courses, register a student, enroll, look up that student’s courses and drop an enrollment.

The four phases use separate server and client programs. Reading them in order shows two design changes directly in the code: how the server handles simultaneous requests, and how student records move from memory to persistent storage.

[Development phases](#development-phases) · [Architecture](#architecture) · [Run locally](#run-locally) · [Verified behavior](#verified-behavior)

## Key Features

- Send a student record over TCP and receive a personalized greeting.
- Create and retrieve student records over HTTP, with concurrent reads and writes coordinated by a read/write lock in Phase 3.
- Browse courses, enroll and drop students, and look up enrollments in MySQL. The server checks course capacity and duplicate enrollments.

## Technologies

| Area | Technologies |
|---|---|
| Networking | Java 25, TCP sockets, HTTP requests and responses |
| Concurrency | Java threads, per-connection handlers, `ReentrantReadWriteLock` |
| Persistence | MySQL 8, JDBC, MySQL Connector/J |
| Development | Apache NetBeans, Ant, VS Code, JDK command-line tools |

## Development phases

| Phase | What it implements |
|---|---|
| [1 · TCP greetings](phase-01-tcp/) | Four console clients send student details to a server on port `5000`. The server reads the message and returns a personalized greeting. |
| [2 · HTTP student records](phase-02-http/) | Clients create and retrieve records with `POST /student` and `GET /student?id=…`. The server parses HTTP over a socket and stores records in memory. |
| [3 · Concurrent HTTP](phase-03-multithreaded-http/) | The server starts a handler thread for each connection. A read/write lock coordinates access to the shared records. Includes a concurrent client, a [standalone VS Code layout](phase-03-multithreaded-http/standalone-http-demo/) and an [alternate packaged submission](phase-03-v1/). The primary packaged client asks for the student ID prefix. The alternate client uses a fixed demonstration prefix when generating student IDs. |
| [4 · Course registration](phase-04-database-integration/) | A menu-driven client sends enrollment requests to a threaded HTTP server. JDBC connects the handlers to MySQL tables for students, courses and enrollments. |

## Run locally

Use a JDK with `java` and `javac` on PATH. JDK 25 is the tested version. Start the server in one terminal, then a client in another. Stop the server with Ctrl+C before trying another phase. NetBeans is optional for the command-line workflow.

### Phases 1–3

From the repository root in **Git Bash**, choose a row and set `phase` to its folder name. Compile one phase at a time into its own output directory.

| Phase folder | Server main | Example client main | Port and expected behavior |
|---|---|---|---|
| `phase-01-tcp` | `server.Server` | `clint1.Clint1` | 5000, TCP greeting |
| `phase-02-http` | `httpserver.HttpServer` | `httpclint.HttpClint` | 8080, HTTP student creation or lookup |
| `phase-03-multithreaded-http` | `httpthredserver.HttpThredServer` | `httpclint.HttpClint` | 8080, one worker per client |
| `phase-03-v1` | `httpthredserver.HttpThredServer` | `httpclint.HttpClint` | 8080, alternate implementation |

```bash
phase=phase-01-tcp
mkdir -p "build/$phase"
javac -encoding UTF-8 -d "build/$phase" "$phase"/*/src/*/*.java
java -cp "build/$phase" server.Server
```

In the second terminal, from the same root:

```bash
java -cp build/phase-01-tcp clint1.Clint1
```

For another row, substitute its folder, server main and client main in those commands. The packaged project sources live under each phase's `<project>/src/<package>/`. To run the standalone Phase 3 variant instead, use the following commands. Run the last command from a second terminal.

```bash
mkdir -p build/standalone
javac -encoding UTF-8 -d build/standalone "phase-03-multithreaded-http/standalone-http-demo/"*.java
java -cp build/standalone HttpThredServer
```

```bash
java -cp build/standalone HttpClint
```

### Phase 4 · MySQL and PowerShell

1. Install MySQL Server and obtain Connector/J. Tests used MySQL 8.0.46 and Connector/J 9.7.0. Start MySQL, open a local SQL session as the schema owner, and execute the following DDL in an empty development database. Create a dedicated local application account using a private password and grant it SELECT, INSERT and DELETE on registration_db. [Connector/J installation](https://dev.mysql.com/doc/connector-j/en/connector-j-installing.html)

   <details><summary>Schema and one fictional course</summary>

   ```sql
   CREATE DATABASE IF NOT EXISTS registration_db;
   USE registration_db;
   
   CREATE TABLE students (
       student_id INT AUTO_INCREMENT PRIMARY KEY,
       name VARCHAR(100) NOT NULL,
       email VARCHAR(100) UNIQUE NOT NULL,
       major VARCHAR(100)
   );
   
   CREATE TABLE courses (
       course_id INT AUTO_INCREMENT PRIMARY KEY,
       title VARCHAR(150) NOT NULL,
       instructor VARCHAR(100),
       capacity INT NOT NULL,
       credits INT NOT NULL
   );
   
   CREATE TABLE enrollments (
       enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
       student_id INT NOT NULL,
       course_id INT NOT NULL,
       enroll_date DATETIME DEFAULT CURRENT_TIMESTAMP,
   
       UNIQUE(student_id, course_id),
       FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
       FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
   );
   INSERT INTO courses (title, instructor, capacity, credits)
   VALUES ('Networks Lab', 'Demo Instructor', 1, 3);
   ```

   </details>

2. From the repository root, compile the working sources:

   ```powershell
   $classes = Join-Path $env:TEMP 'java-client-server-phase4'
   New-Item -ItemType Directory -Force -Path $classes | Out-Null
   $sources = Get-ChildItem 'phase-04-database-integration/Source code/src' -Filter '*.java'
   javac -encoding UTF-8 -d $classes $sources.FullName
   ```

3. Supply your local Connector/J JAR and database credentials, then start the server in the same terminal:

   ```powershell
   $driver = Read-Host 'Full path to the Connector/J JAR'
   $db = Get-Credential -Message 'MySQL account for registration_db'
   $env:PORTFOLIO_DB_URL = 'jdbc:mysql://127.0.0.1:3306/registration_db'
   $env:PORTFOLIO_DB_USER = $db.UserName
   $env:PORTFOLIO_DB_PASSWORD = $db.GetNetworkCredential().Password
   java -cp "$classes;$driver" DBserver
   ```

4. The server listens on port 8080. The console client connects to localhost:8080. Start the client in a second PowerShell terminal:

   ```powershell
   java -cp "$env:TEMP\java-client-server-phase4" DBclient
   ```

   List courses, add a fictional student, enroll using the returned IDs, then view and drop the enrollment. Stop the server with `Ctrl+C`.

## Architecture

Phase 1 exchanges greetings over TCP. Phases 2 and 3 parse HTTP and keep student records in memory. Only Phase 4 uses persistent MySQL storage. `DBclient` sends HTTP over a TCP connection to `DBserver`. The listener starts a `ClientHandler` for each accepted connection. The handler issues SQL through JDBC and MySQL Connector/J.

![Phase 4 UML component view: Java client to Java server over HTTP, server to MySQL through JDBC](docs/diagrams/phase-4-component-diagram.svg)

[Editable model · Phase 4 UML component view: Java client to Java server over HTTP, server to MySQL through JDBC](docs/diagrams/phase-4-component-diagram.dot)

### HTTP and JDBC connections

![HTTP and JDBC connections (original overview)](docs/diagrams/phase-4-architecture.png)

## Request handling and enrollment

![UML sequence for accepting a TCP connection and dispatching an HTTP request](docs/diagrams/http-request-sequence-diagram.png)

[Editable model · UML sequence for accepting a TCP connection and dispatching an HTTP request](docs/diagrams/http-request-sequence-diagram.mmd)

![Enrollment request with validation, two missing-record paths, duplicate, capacity, insert and SQL error](docs/diagrams/enrollment-sequence-diagram.png)

[Editable model · Enrollment request with validation, two missing-record paths, duplicate, capacity, insert and SQL error](docs/diagrams/enrollment-sequence-diagram.mmd)

For a database containing an eligible fictional student 1 and course 1, this is a representative request and the success response built by the handler. The request body is form-encoded.

```http
POST /enroll HTTP/1.1
Host: localhost:8080
Content-Type: application/x-www-form-urlencoded
Content-Length: 24

student_id=1&course_id=1
```

```http
HTTP/1.1 200 OK
Content-Type: text/plain
Content-Length: 21

Enrolled successfully
```

Missing records yield 404, duplicate enrollment yields 409, and a full course yields 403 in sequential tests. Enrollment and removal share a ClientHandler class lock. Within one server JVM, enrollment checks and writes run one at a time, including across different courses. A second server process or direct database writer does not share this lock. MySQL independently enforces unique student/course pairs.

## Registration data

![Required student and course relationships with one-to-many multiplicities and a unique enrollment pair](docs/diagrams/enrollment-entity-relationship-diagram.svg)

[Editable model · Required student and course relationships with one-to-many multiplicities and a unique enrollment pair](docs/diagrams/enrollment-entity-relationship-diagram.dot)

Each enrollment has its own primary key. Both foreign keys are required. Deleting a parent cascades to its enrollments. The database enforces one row per student/course pair.

## Verified behavior

The local database checks used **MySQL 8.0.46**, **Connector/J 9.7.0** and disposable records.

| Check | Observed result |
|---|---|
| TCP greetings | All **4 of 4** supplied clients received greetings. |
| HTTP student records | Create and lookup returned HTTP `200`. The retrieved record matched the submitted record. |
| Concurrent reads | **8 of 8** reads returned the expected record in each of the three Phase 3 layouts. |
| Database enrollment | Course listing, student creation, enrollment, lookup and drop succeeded. Two simultaneous requests for the same enrollment returned 200 and 409. Two students requesting the final seat returned 200 and 403. Independent SQL row counts were one in each case. Drop and subsequent re-enrollment also succeeded. The supplied console client also retrieved the fixture course. |

Phases 2 and 3 lose their in-memory records when the server stops. Phase 4 requires a running MySQL instance and a separately supplied JDBC driver. The verification covers local demonstration with fictional data.

## Contributors

**Maa'n Harahsheh** and **Laith Bitar** worked together across all four phases, including the alternate Phase 3 implementation.
