
# Smart Campus API - Sensor & Room Management

**Student Name:** P. Savindu Kaveen De Silva  
**UOW ID/ IIT IT:** w2120609/20232714  
**University:** Informatics Institute of Technology  
**Module:** Client-Server Architectures (5COSC022W)  

---

## Overview
The Smart Campus API is a robust, highly available RESTful web service built using JAX-RS (Jersey) and hosted on an embedded Grizzly server. It provides a seamless interface for managing campus rooms and an array of IoT sensors. The API strictly adheres to RESTful architectural patterns, utilizes proper HTTP status codes, and relies entirely on thread-safe in-memory data structures without external database dependencies.

## Build and Launch Instructions

**1. Prerequisites**
Ensure you have Java 11 (or higher) and Maven installed on your machine.

**2. Clone the Repository**
Open your terminal and run the following commands to clone the project and navigate into the directory:
```bash
git clone <your-github-repo-url>
cd <repository-folder>
```

**3. Build the Project**
Run the following Maven command to resolve all dependencies and build the application:
```bash
mvn clean install
```

**4. Launch the Server**
Run the `Main.java` class directly from your IDE, or execute the compiled classes via Maven. The embedded Grizzly server will start and bind to port 8080.
* **API Base Path:** `http://localhost:8080/api/v1/`

---

## Sample cURL Commands

*Note: The following commands are formatted for the standard Windows Command Prompt (cmd).*

**1. Get API Discovery Metadata**
```cmd
curl -X GET http://localhost:8080/api/v1/
```

**2. Create a New Room (POST)**
```cmd
curl -v -X POST http://localhost:8080/api/v1/rooms -H "Content-Type: application/json" -d "{\"id\":\"LIB-301\", \"name\":\"Library Quiet Study\", \"capacity\":50}"
```

**3. Get All Rooms (GET)**
```cmd
curl -X GET http://localhost:8080/api/v1/rooms
```

**4. Get a Specific Room by ID (GET)**
```cmd
curl -X GET http://localhost:8080/api/v1/rooms/LIB-301
```

**5. Create a Sensor (POST)**
```cmd
curl -v -X POST http://localhost:8080/api/v1/sensors -H "Content-Type: application/json" -d "{\"id\":\"TEMP-001\", \"type\":\"Temperature\", \"status\":\"ACTIVE\", \"currentValue\":22.5, \"roomId\":\"LIB-301\"}"
```

**6. Get All Sensors with Optional Filter (GET)**
```cmd
curl -X GET "http://localhost:8080/api/v1/sensors?type=Temperature"
```

**7. Add a Sensor Reading (POST to Sub-Resource)**
```cmd
curl -v -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings -H "Content-Type: application/json" -d "{\"id\":\"EVT-991\", \"timestamp\":1713870000, \"value\":24.1}"
```

**8. Get Sensor History (GET from Sub-Resource)**
```cmd
curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

**9. Test Error Handling (DELETE 409 Conflict)**
```cmd
curl -v -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

**10. Test Error Handling (POST 403 Forbidden)**
*Note: Requires creating a sensor with status MAINTENANCE first.*
```cmd
curl -v -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings -H "Content-Type: application/json" -d "{\"id\":\"EVT-999\", \"timestamp\":1713870000, \"value\":24.1}"
```

---

## Coursework Report: Conceptual Questions

### Part 1: Service Architecture & Setup

**1.1 JAX-RS Lifecycle & Data Synchronization**  
By default, JAX-RS resources operate on a per-request lifecycle, meaning the runtime instantiates a completely new instance of the Resource class for every incoming HTTP request. Because this application relies entirely on in-memory data structures (like maps and lists) instead of a persistent database, this concurrent, multi-threaded environment introduces a severe risk of race conditions, data corruption, or data loss if multiple requests attempt to modify the collections simultaneously. To prevent this, the in-memory data structures must be fundamentally thread-safe. This is achieved by utilizing concurrent collections (such as `ConcurrentHashMap` for storing entities and `CopyOnWriteArrayList` for nested collections) or by explicitly synchronizing blocks of code that handle write operations, ensuring data integrity across the application.

**1.2 Hypermedia and HATEOAS in RESTful Design**  
The provision of "Hypermedia" (HATEOAS - Hypermedia As The Engine Of Application State) is considered a hallmark of advanced RESTful design because it transforms the API into a self-documenting and dynamically discoverable system. By embedding navigational links directly within the JSON responses (such as mapping the "rooms" and "sensors" paths in our root discovery endpoint), client applications can dynamically traverse the API without relying on rigidly hardcoded URLs or external static documentation. This approach immensely benefits client developers by decoupling the client logic from the server's internal routing structure. If the backend needs to evolve or change endpoint paths in the future, it can do so without breaking client implementations, greatly enhancing system maintainability and resilience.

### Part 2: Room Management

**2.1 Payload Size vs. Client Processing (Room Retrieval)**  
When returning a list of rooms, there is a fundamental trade-off between returning only the IDs versus returning the fully hydrated room objects. Returning only IDs minimizes the payload size, vastly reducing network bandwidth consumption and server-side serialization time. However, this forces the client to make subsequent, separate HTTP GET requests for every individual ID to retrieve the necessary metadata, leading to the "N+1 query problem" and significantly increasing client-side processing and overall latency. Conversely, returning full room objects increases the initial network payload size but allows the client to render the complete UI in a single network round-trip. For a "Smart Campus" dashboard that requires immediate display of room names and capacities, returning full objects (or a slightly truncated summary object) is generally preferred to optimize client performance and reduce total request overhead.
 
**2.2 Idempotency in DELETE Operations**  
Yes, the implemented `DELETE /{roomId}` operation is fully idempotent. In REST architectural constraints, an operation is considered idempotent if making multiple identical requests has the same effect on the server's state as making a single request. In our implementation, if a client sends a `DELETE` request for "LIB-301", the server removes the room and returns a `204 No Content` status. If the client mistakenly sends the exact same `DELETE` request for "LIB-301" again immediately afterward, the server state does not change (the room remains deleted). The server simply evaluates the map, realizes the resource is already gone, and returns a `404 Not Found`. Despite the HTTP status code changing between the first and second request, the underlying resource state on the server remains perfectly identical, thus satisfying the definition of idempotency.

### Part 3: Sensors & Filtering

**3.1 Content-Type Constraints and Media Mismatches**  
By explicitly annotating the `POST` method with `@Consumes(MediaType.APPLICATION_JSON)`, we strictly define the contract for incoming data. If a client attempts to bypass this by sending a payload in `text/plain` or `application/xml`, the JAX-RS runtime intercepts the request before it even reaches our Java method. Because the framework cannot find a suitable `MessageBodyReader` to translate the unsupported format into our `Sensor` POJO, JAX-RS automatically aborts the request and returns an HTTP `415 Unsupported Media Type` response. This built-in validation protects the application logic from malformed data and parsing exceptions.

**3.2 Query Parameters vs. Path Parameters for Search Logic**  
Implementing filtering via `@QueryParam` (e.g., `/sensors?type=CO2`) is architecturally superior to using a path parameter (e.g., `/sensors/type/CO2`) because it correctly aligns with REST semantics. Path parameters are designed to identify specific, unique resources or hierarchical relationships (like pointing to a specific ID). Query parameters, however, are designed to act as modifiers, filters, or sorting criteria applied to a broader collection. Using query strings makes the API highly extensible; if we later need to add multiple filters simultaneously (e.g., `/sensors?type=CO2&status=ACTIVE`), query parameters handle this cleanly, whereas stacking multiple path variables would create brittle and confusing URL structures.

### Part 4: Deep Nesting with Sub-Resources

**4.1 The Sub-Resource Locator Pattern**  
The Sub-Resource Locator pattern is a powerful architectural tool for managing complexity in large RESTful APIs. Instead of defining deeply nested, monolithic paths (e.g., `@Path("/sensors/{id}/readings/{rid}")`) inside a single, massive controller class, this pattern delegates the request handling to a completely separate Java class (in this case, `SensorReadingResource`). This provides immense benefits for maintainability and enforces the Single Responsibility Principle. The `SensorResource` class remains solely responsible for the lifecycle of the sensor itself, while the `SensorReadingResource` class encapsulates all logic related to telemetry data. It allows us to modularize the API, making the codebase easier to read, test, and scale as the "Smart Campus" project grows in complexity.

### Part 5: Advanced Error Handling, Exception Mapping & Logging

**5.1 Dependency Validation (422 vs. 404)**  
When a client submits a valid JSON payload to create a Sensor, but the `roomId` specified inside that JSON does not exist, an HTTP 422 (Unprocessable Entity) is semantically more accurate than an HTTP 404 (Not Found). A 404 status implies that the target URI itself (`/api/v1/sensors`) could not be found or routed by the server. A 422 status communicates that the server successfully routed the request and parsed the JSON syntax, but the semantic content (the business logic regarding the foreign key) was invalid and could not be processed.

**5.2 The Global Safety Net & Cybersecurity Risks**  
Exposing internal Java stack traces to external API consumers is a critical security vulnerability. A raw stack trace leaks sensitive internal architecture details, including the specific frameworks being used (e.g., Jersey, Jackson), their exact version numbers, internal file paths, database structure clues, and the exact lines of code where execution failed. Attackers can cross-reference this leaked library version information against known CVE (Common Vulnerabilities and Exposures) databases to identify specific exploits, turning a simple bug into a targeted roadmap for server infiltration. The `ExceptionMapper<Throwable>` prevents this by intercepting all unhandled exceptions and returning a safe, sanitized generic HTTP 500 error body.

**5.3 API Request & Response Logging Filters**  
Utilizing JAX-RS `ContainerRequestFilter` and `ContainerResponseFilter` interfaces for logging is highly advantageous because it applies the architectural concept of "Cross-Cutting Concerns." Rather than manually writing `Logger.info()` inside every single resource method (which violates the DRY - Don't Repeat Yourself - principle and clutters business logic), filters provide a centralized interceptor. This guarantees that 100% of API traffic is logged consistently, completely decoupling the observability metrics from the core room/sensor application logic.
