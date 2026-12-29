# Employee Management System: Project Walkthrough

This document maps the repository as it exists, explains the runtime paths, and gives a file-by-file reading guide. “Line guide” groups related lines or declarations; it explains what each block does without repeating Java/HTML syntax that is self-explanatory. Generated `.class` files cannot meaningfully be read as source, so their role is identified in the inventory section.

## 1. What the project is

This is a Java 21 / Spring Boot application with a React/Vite frontend over one employee database:

* A REST API under `/api/**`, secured with bearer JWTs and stateless requests.
* A React single-page application built by Vite. In development Vite proxies API requests to Spring Boot; the production bundle is written to Spring Boot's static resources.

The main domain is `Employee`. Roles are `SUPERUSER`, `ADMIN`, and `EMPLOYEE`. The first superuser is created through a one-time setup flow. Employee passwords are BCrypt hashes. JPA repositories persist employees, a singleton setup flag, and request audit records. PostgreSQL is the normal runtime database; tests use H2.

## 2. Full application workflow

### Startup and first setup

1. `EmployeeManagementSystemApplication.main` sets the JVM default time zone to UTC, then starts Spring Boot.
2. Spring reads `application.properties`, imports a root `.env` file when present, and resolves database/JWT settings. Process environment variables take precedence over imported values.
3. JPA maps `Employee`, `SystemConfiguration`, and `AuditLog` to tables. Hibernate is configured with `ddl-auto=update`.
4. `SystemConfigurationInitializer` checks for configuration row `id=1`; when absent it creates it with `setupCompleted=false`.
5. React calls public `GET /api/setup/status` to decide whether to show initial setup or sign-in. Its setup form posts username/password to `POST /api/setup/superuser`.
6. Setup obtains a pessimistic write lock on configuration row 1, rejects a completed setup or an existing superuser, BCrypt-hashes the password, saves the `SUPERUSER`, and marks configuration complete in the same transaction. This makes concurrent first-time setup attempts serialize.

### React login and role dashboards

1. The React login form posts JSON credentials to `POST /api/auth/login`.
2. `AuthService` loads the account, checks enabled state and BCrypt password, and returns a signed JWT plus username/role values.
3. React stores the token in tab-scoped `sessionStorage` and sends it as a Bearer token on API calls. Startup verifies an existing token with `GET /api/auth/me`.
4. React chooses its dashboard from the returned role: superuser, admin, or employee. UI navigation is role-specific, but the UI is only a convenience layer.
5. Spring Security enforces permissions on the API. `/api/superuser/**` requires `SUPERUSER`; `/api/admin/**` and employee management endpoints allow `ADMIN`/`SUPERUSER`; `/api/employees/me` GET/PATCH allows all three roles. Service checks prevent admins from editing or deleting admin/superuser records and only superusers may assign `ADMIN`.
6. The employee dashboard/profile uses `/api/employees/me`; the directory uses paginated employee search and create/PATCH/delete endpoints. Sign-out clears the tab token. The current JWT is not server-revoked and remains valid until expiry.

### API login and authenticated calls

1. `POST /api/auth/login` accepts `LoginRequest`; `AuthService` finds the employee, checks enabled state and BCrypt password, then asks `JwtService` to sign a token containing username as subject and role claim.
2. The response returns a bearer token, token type, expiry seconds, username, and role authority.
3. The caller sends `Authorization: Bearer <token>`. `JwtAuthenticationFilter` validates signature/expiry, reloads the current employee, and places a Spring `Authentication` with current authorities into the security context.
4. The API chain is stateless. It applies URL role rules, then controllers/services execute. Errors are converted to `ApiResponse` by security handlers or `ApiExceptionHandler`.
5. The request logging filter creates trace/span IDs, adds response headers, times the request, and persists an `AuditLog` in a separate transaction.

### Employee management

* `POST /api/employees`: validates the request, rejects duplicate username/email/phone and forbidden role changes, hashes the password, saves and returns a safe response DTO.
* `GET /api/employees`: accepts paging, sort and filters. Text fields use case-insensitive substring matching; numeric/role/state/date fields have exact or range semantics. Combined filters are ANDed; keyword matches any of username/name/email/phone.
* `GET /api/employees/{id}`: fetches one record or returns 404.
* `GET /api/employees/me`: looks up the authenticated principal's username. All authenticated roles may call it.
* `PUT /api/employees/{id}`: validates and updates profile fields, optionally replaces the password hash, checks uniqueness and role rules.
* `PATCH /api/employees/{id}`: updates only supplied non-null fields. It supports username, first/last name, email, phone, password, role, enabled state and DOB; omitted/null properties remain unchanged. Passwords are BCrypt-hashed, uniqueness and role rules are enforced, and an empty object is effectively a no-op. DOB cannot be cleared to null through this endpoint.
* `PATCH /api/employees/me`: accepts the same DTO but the controller retains only first/last name, email, phone and DOB, then resolves the employee from the authenticated username.
* `DELETE /api/employees/{id}`: checks existence and role scope before deleting; admins may delete employee-role accounts, superusers may manage any account.
* `GET /api/admin/dashboard`: returns account/admin/employee totals to admins and superusers.
* `GET /api/setup/status`: public setup-completion state used by React before showing setup or sign-in.

The API security rules permit unauthenticated setup status, `POST /api/setup/superuser`, and `POST /api/auth/login`. `/api/auth/**` otherwise requires authentication. `/api/superuser/**` requires `SUPERUSER`; `/api/admin/**` allows `ADMIN` and `SUPERUSER`; self-profile GET/PATCH allows all roles; remaining employee routes allow admin/superuser, with service-level limits on admin targets.

### Auditing and errors

`RequestLoggingFilter` wraps request handling. It accepts a valid W3C `traceparent` trace ID or generates one, always creates a span ID, publishes `X-Trace-Id`, `X-Span-Id`, and `traceparent`, then records user/role, remote IP, capped User-Agent, endpoint, method, status and elapsed time. `ApiExceptionHandler` stores safe error context on the request; the filter combines it with response status. `AuditLogService.saveAuditLog` uses `REQUIRES_NEW` so an audit write is independent of the business transaction and catches failures so logging does not replace the original response. The superuser API exposes recent errors and audit records.

### Running and exercising it

The README describes copying `.env.example` to `.env`, starting PostgreSQL with Docker Compose, then running the React dev server (`cd frontend; npm install; npm run dev`) alongside Spring Boot. For a Spring-served production bundle, run `npm run build` in `frontend` first. Import the Postman collection and run initial setup, login, then create employee. Tests use the `test` profile and in-memory H2.

## 3. File-by-file guide

### Root configuration and documentation

* `README.md` — lines 1–18 introduce the app and stack; 20–38 list features and intended tree; 40–58 prerequisites and database/env setup; 60–78 run commands and URL; 80–99 Postman sequence; 101–109 tests; remaining sections cover contribution, roadmap and authors. Some tree/typographic characters display incorrectly in this checkout, and the documented package tree is older than the actual `com/EMS/ems` package.
* `pom.xml` — lines 1–17 identify Maven model, Spring Boot parent 4.2.0, artifact coordinates and Java/JJWT versions. The dependencies cover MVC/Jackson, JPA, Security, validation, PostgreSQL, JJWT and test/H2. Thymeleaf dependencies were removed when the UI moved to React. The Spring Boot Maven plugin packages the backend.
* `docker-compose.yml` — `postgres-db` uses PostgreSQL 17, env-backed database credentials, host port 5436, a named persistent volume and readiness health check. `mysql-db` and `phpmyadmin` are opt-in under the `mysql` profile; they are not the configured default application DB. Bottom declarations name both volumes.
* `.env.example` — documents the environment keys for PostgreSQL, JWT and optional MySQL. It contains placeholders, not live configuration. `.env` is local ignored configuration; its values are intentionally not reproduced here.
* `.gitignore` — ignores Maven/build output, IDE metadata, local environment secrets, logs and database dumps, with exceptions for nested source build folders.
* `.gitattributes` — Git text/line-ending normalization settings.
* `.mvn/wrapper/maven-wrapper.properties` — Maven Wrapper distribution metadata; used by `mvnw`/`mvnw.cmd` to provision/run Maven.
* `mvnw` — Unix shell wrapper bootstrap and launcher; `mvnw.cmd` — equivalent Windows batch wrapper. These are Maven infrastructure scripts, not application behavior.
* `postman/EMS-Postman-Collection.json` — collection metadata and variables, then three request groups: initial superuser setup, login (test script saves JWT), employee creation (test script saves employee ID), plus privileged audit-log retrieval. Request scripts assert response shapes and status codes.

### Spring Boot entry point, config and controllers

* `src/main/java/com/EMS/ems/EmployeeManagementSystemApplication.java` — package/imports; class annotation enables Boot component scanning/autoconfiguration; `main` sets UTC before `SpringApplication.run`.
* `config/SystemConfigurationInitializer.java` — component and repository injection; implements `CommandLineRunner`; at startup creates setup row 1 with false if missing, otherwise prints that status was loaded.
* `config/SecurityConfig.java` — BCrypt password encoder; first chain secures `/api/**` as stateless JWT endpoints, maps JSON auth errors, and enforces role rules. Second chain permits only the React root/index/bundled assets and denies other non-API paths. The request filter is positioned in both chains and its servlet auto-registration is disabled.
* `controller/AdminController.java` — returns account totals for the admin dashboard at `GET /api/admin/dashboard`; SecurityConfig restricts it to admins/superusers.
* `controller/ApiSetupController.java` — exposes public `GET /api/setup/status` for React, and `POST /api/setup/superuser` validates JSON and delegates to setup service; returns 201 on success and a safe 400 response for rejected setup. Logs error class/location metadata without returning internal exception details.
* `controller/AuthController.java` — `POST /api/auth/login` delegates credentials and wraps the JWT response; invalid credentials become generic 401. `GET /me` returns current username/authorities. `POST /logout` tells stateless API clients to discard their token; JWT is not server-side revoked.
* `controller/EmployeeController.java` — class maps `/api/employees`; `POST` validates/registers, `GET` parses filters/sort/paging, `GET /{id}` and `/me` fetch records, `PUT /{id}` performs full update, and `PATCH /{id}` performs a partial update. `PATCH /me` strips privileged/unrelated fields and applies personal contact changes to the authenticated employee. DELETE passes caller's superuser status for target-role enforcement. Responses use the API envelope.
* `controller/SuperuserController.java` — maps `/api/superuser`; dashboard reports setup and role counts; employee list, recent errors and audit records are paginated. Shared validator rejects negative page, size below 1 or size over 100. Security config enforces access before these methods run.

### DTOs (API boundary objects)

* `dto/ApiResponse.java` — generic JSON envelope fields; factories attach trace/span from MDC; error factory maps HTTP status to stable public error codes.
* `dto/LoginRequest.java` — username/password record with required-field validation.
* `dto/LoginResponse.java` — token, token type, expiry, username and roles returned after successful login.
* `dto/SuperuserSetupRequest.java` — validates setup username to 4–30 letters/digits/underscore and password to 10–72 characters.
* `dto/EmployeeRequest.java` — create payload; validates username/name/email/phone/password, optional role and nonfuture DOB.
* `dto/EmployeeUpdateRequest.java` — same profile validations, optional password and role; omitted password means retain current hash.
* `dto/EmployeePatchRequest.java` — every property is optional; annotations validate supplied values, and the service treats null/omitted fields as unchanged. Supports partial changes to employee identity/contact fields, password, role, enabled state and DOB.
* `dto/EmployeeResponse.java` — public safe employee projection and `from` mapper; deliberately excludes password/hash and timestamps.
* `dto/PagedResponse.java` — stable page envelope (`content`, page/size, counts, first/last); mapper avoids exposing Spring's internal Page serialization.
* `dto/AuditLogResponse.java` — privileged full audit projection, including user/client metadata and error message; static mapper copies entity fields.
* `dto/ErrorAuditResponse.java` — narrower recent-error projection that omits username, role, IP and device; static mapper.

### Entities and repositories

* `entity/Role.java` — the three role enum values stored as names.
* `entity/Employee.java` — JPA mapping to `employees`; generated ID, unique username/email/phone constraints, names/contact, password hash, string role, enabled flag, DOB, created/updated timestamps. Lifecycle callbacks initialize/update timestamps. Remaining methods are getters/setters used by JPA and services.
* `entity/SystemConfiguration.java` — table with manually assigned singleton ID and `setupCompleted` boolean; constructor/accessors support initializer and transactional setup.
* `repository/EmployeeRepository.java` — Spring Data JPA derived queries for case-insensitive username/email, uniqueness checks, role queries/counts, plus `JpaSpecificationExecutor` for advanced filtering.
* `repository/SystemConfigurationRepository.java` — CRUD plus `findByIdForUpdate`, a pessimistic-write-lock query that serializes one-time setup.

### Services and security

* `service/SetupService.java` — injects employee/config repositories and password encoder. Read-only setup status reads row 1. Transactional setup locks config, enforces one-time/single-superuser and unique username rules, creates hashed superuser, flips setup flag.
* `service/UserDetailsServiceImpl.java` — loads employee by username ignoring case and adapts it to Spring Security `UserDetails`, translating enum role into a `ROLE_...` authority and enabled state into account state.
* `service/AuthService.java` — read-only login lookup, rejects missing/disabled/bad-password users with same generic exception, generates token and `LoginResponse` on success.
* `service/JwtService.java` — injects base64 secret and millisecond expiry; derives HMAC signing key; generates signed subject/role/iat/exp token; parses and verifies claims; validity catches JWT/argument errors; reports expiry in seconds.
* `security/JwtAuthenticationFilter.java` — reads Bearer header; absent header continues unauthenticated; validates token, loads current user and sets authentication if enabled and not already set; malformed/expired tokens clear context; always continues to Spring's authorization checks.
* `service/EmployeeService.java` — interface contracts for create, search, get, update and delete.
* `service/EmployeeServiceImpl.java` — constructor injects repository/encoder. `register` checks uniqueness, defaults role, prohibits superuser creation and restricts ADMIN creation, hashes password, saves and maps. `searchEmployees` validates DOB range then builds JPA predicates for exact ID/role/enabled/DOB, year/range, substring fields and a multi-field keyword OR; all separate filters combine with AND. `normalize` trims/lowercases; `escapeLike` protects `%`, `_`, and backslash wildcard semantics. Read methods map found entities or throw 404 exception. `update` checks ID, uniqueness excluding current entity, optional password replacement and same role rules, then saves. `patch` loads one employee, validates/checks uniqueness only for supplied values, applies each non-null field, encodes a supplied password, and enforces role rules. Blank supplied names/contact identity values are rejected. `delete` verifies existence then deletes. Transaction annotations define read-only vs write boundaries.

### Exceptions and request logging

* `exception/EmployeeNotFoundException.java`, `DuplicateEmployeeDataException.java`, `BusinessRuleViolationException.java` — small named runtime exception types used to distinguish 404, 409 and business-input 400 cases.
* `exception/ApiExceptionHandler.java` — controller advice. Individual handlers map missing employee, duplicate data, business rule, bean validation, missing/wrong parameters, malformed JSON, filesystem/I/O, network and DB errors to consistent HTTP/API envelopes. `recordExceptionForAudit` stores class/location in MDC and request attribute. `errorLocation` finds first project stack frame. Route-not-found/method-not-allowed handlers produce 404/405; catch-all masks unexpected internals with generic 500. `errorResponse` centralizes envelope creation.
* `logging/AuditAction.java` — enumerated action labels. The request filter currently records generic `API_REQUEST`, `API_ERROR`, or `ACCESS_DENIED`; other labels are available but not emitted by the shown service flow.
* `logging/AuditLog.java` — JPA table mapping for trace/span, action, caller/client fields, request/status/duration, message/error diagnostics and creation instant. `@PrePersist` fills timestamp; accessors support mapping and persistence.
* `logging/AuditLogRepository.java` — CRUD and derived filters by user/action/trace/endpoint/status; pageable recent errors query.
* `logging/AuditLogService.java` — saves in `REQUIRES_NEW`, catches persistence/runtime failures, and provides read queries plus descending paginated error/full-audit views.
* `logging/RequestErrorContext.java` — request-scoped attribute carrying safe error type/message/location from exception handler to filter; helper extracts first application stack frame, with fallback.
* `logging/RequestLoggingFilter.java` — validates incoming traceparent or generates trace ID; makes span; records/restores prior MDC values; measures duration; sets correlation response headers; captures thrown failures and chooses status/action; reads authenticated principal and request metadata; combines handled error context; builds/saves audit record; logs completion; cleanup runs even when audit persistence fails.
* `src/main/resources/logback-spring.xml` — obtains log path and common trace-aware pattern; configures console, rolling application, ERROR-threshold error, and request-access appenders; size/time rotation with history/size caps; attaches request filter logger to access file and all INFO+ logs to root appenders.

### React frontend, app settings and tests

* `src/main/resources/application.properties` — app name; optional `.env` import; server port 8080; PostgreSQL URL/user/password placeholders/defaults; Hibernate update/SQL settings; JWT secret/expiry; Logback path/levels and Hibernate diagnostics.
* `frontend/package.json` — React/React DOM runtime dependencies and Vite scripts for development, production build and preview.
* `frontend/vite.config.js` — enables the React plugin, serves dev UI on port 5173, proxies `/api` to Spring Boot on 8080, and writes production output to `src/main/resources/static`.
* `frontend/index.html` — SPA document shell with the `#root` mount and module entry.
* `frontend/src/main.jsx` — creates the React root and loads the app and stylesheet.
* `frontend/src/api.js` — token session-storage helpers and fetch wrapper; attaches bearer authorization, parses standard API envelopes, and surfaces API/network errors.
* `frontend/src/App.jsx` — setup/login state; role selection and navigation; superuser/admin/employee dashboards; directory create/search/paging/partial update/delete; own-profile update; and superuser audit view. The server remains responsible for authorization.
* `frontend/src/styles.css` — responsive sidebar, forms, directory tables, cards, notices, mobile layout, and sign-in/setup visual design.
* `src/test/resources/application-test.properties` — H2 in-memory DB in PostgreSQL compatibility mode, create/drop schema, test-only JWT values and quiet SQL.
* `src/test/java/com/EMS/ems/EmployeeManagementSystemApplicationTests.java` — boots MockMvc under `test`; injects repositories/encoder; resets DB/setup row per test. Lifecycle test creates superuser, rejects second setup, creates employee as mocked superuser, checks unauthenticated denial, fetches employee, and verifies password hash and safe response. Second test rejects invalid setup. Test class explicitly does not exercise real login/JWT logic.

## 4. Remaining repository files and generated material

* `.idea/.gitignore`, `compiler.xml`, `encodings.xml`, `jarRepositories.xml`, `misc.xml`, `vcs.xml`, and `workspace.xml` — IntelliJ project/compiler/encoding/repository/VCS/local workspace settings. They affect developer IDE state, not runtime behavior. `workspace.xml` is machine/user-specific and should not be treated as application documentation.
* `logs/ems-access.log`, `ems-application.log`, `ems-error.log` — runtime output from prior runs. Each log line is diagnostic evidence, not source code: access shows request lifecycle, application shows framework/app events, error contains ERROR-level records. These can include operational metadata and should be handled as private runtime data. Logback config controls future formatting/rotation.
* `target/classes/**` — compiled resources and Java bytecode produced by Maven. Application properties and the built React index/assets are copied inputs; `.class` files are compiler output and not editable source. They are reproducible from `src/main`, `frontend`, and the Maven/npm build steps.
* `target/test-classes/**` — compiled tests and copied test properties; generated by Maven.
* `target/maven-status/**` — Maven compiler bookkeeping lists of inputs, dependencies and outputs; generated and disposable.
* `target/surefire-reports/**` — prior test reports/dump streams generated by Surefire. XML/text summarize test outcome; dump streams are diagnostics from prior test executions. They are not source files.
* The Maven wrapper JAR is not present in the listed files; `.gitignore` explicitly ignores it. Wrapper scripts may download/provision it when needed.

## 5. Important behavior and limits visible in the code

* The React production bundle is generated by `npm run build` into Spring's static resources. During development use Vite's `/api` proxy to the backend.
* API logout does not revoke a JWT; client discards it and it remains usable until expiry unless employee is disabled or signing configuration changes.
* React navigation is role-aware for convenience, while API endpoint matchers and service checks enforce the actual permissions.
* `/api/superuser/**` (including audit logs) requires `SUPERUSER`; `/api/admin/**` allows `ADMIN` and `SUPERUSER`. Admins may update/delete employee-role accounts only.
* The normal database config is PostgreSQL; optional MySQL Compose services are not selectable in current `application.properties` without changing datasource settings.
* `ddl-auto=update` is convenient for development but no migration tool/schema history is present in this repository.
* The tests use mocked Spring Security users for protected employee operations; their comments and README correctly say login/JWT behavior itself is not covered.

## 6. Suggested reading order

Start with `pom.xml`, `application.properties`, and `frontend/package.json`; then read the application class and `SecurityConfig`. Follow setup through `frontend/src/App.jsx` → `ApiSetupController` → `SetupService` → repositories/entities. Follow login through `AuthController` → `AuthService` → `JwtService`, then inspect `JwtAuthenticationFilter`. For CRUD, read `frontend/src/App.jsx` → `EmployeeController` → `EmployeeService`/`EmployeeServiceImpl` → `EmployeeRepository` → DTO/entity. Finish with exception handling, request audit logging, React styles, Postman and tests.
