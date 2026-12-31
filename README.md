# Employee Management System (EMS)

A web-based Employee Management System developed using Java, Spring Boot, Spring Security, JWT Authentication and PostgreSQL.

This project aims to simplify employee management through secure authentication, role-based access and employee record management.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 4.2.0 | Application framework |
| Spring Security | Application security |
| JWT | Token-based authentication |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| PostgreSQL | Relational database |
| React | Role-specific single-page frontend |
| Vite | Frontend development server and production bundler |
| Maven | Dependency management and build |

## Project Features

- Initial superuser setup
- Superuser authentication
- Employee management
- Employee registration
- Employee CRUD operations
- JWT-based authentication
- Spring Security integration
- Role-based access control
- Employee dashboard
- Superuser dashboard
- Admin dashboard
- Employee self-service profile
- Searchable employee directory with create, partial update and delete
- Secure application endpoints

*Features are being developed and expanded.*

## Project Structure

```text
employee-management-system/
├── frontend/                    React + Vite application
│   ├── src/components/          Shared UI and layout components
│   ├── src/pages/               Auth, dashboards, directory, attendance, and payroll pages
│   ├── src/services/api.js      JWT API client
│   ├── src/styles/styles.css    Global stylesheet
│   ├── src/utils/roles.js       Role label and helper utilities
│   ├── src/App.jsx              App bootstrap, session state, and page routing
│   ├── src/main.jsx             React root entry point
│   └── vite.config.js           Dev proxy and Spring static build target
├── src/main/java/com/EMS/ems/   Spring Boot API and services
├── src/main/resources/          Application config and generated React bundle
├── src/test/                    Backend tests
├── docker-compose.yml           PostgreSQL and optional MySQL
├── mvnw / mvnw.cmd              Maven wrapper scripts
└── pom.xml                      Backend dependencies and build
```

## Prerequisites

Install the following before running the application:

- JDK 21
- IntelliJ IDEA
- PostgreSQL
- Git
- Maven (optional, as Maven Wrapper is included)

## Database Configuration

The application uses PostgreSQL.

Before starting the application or database containers, copy `.env.example` to `.env` and replace `EMS_DB_PASSWORD` and `EMS_JWT_SECRET` with private values. The application loads `.env` from the project root; operating-system environment variables override it. Generate a fresh JWT secret with `openssl rand -base64 32`. Do not commit real credentials or share them in logs or screenshots. PostgreSQL is the application database and starts with `docker compose up -d postgres-db`. MySQL and phpMyAdmin remain optional and can be started with `docker compose --profile mysql up -d mysql-db phpmyadmin` after setting their variables in `.env`.

The PostgreSQL Compose service creates `ems_database` and listens on port `5436`, matching the application defaults. For an external PostgreSQL server, adjust `EMS_DB_URL`, `EMS_DB_USERNAME`, and `EMS_DB_PASSWORD` in `.env`.

Use your own database credentials and a secure JWT signing key. Do not commit passwords, signing keys or other secrets to GitHub.

## Run the Application

Clone the repository:

```bash
git clone https://github.com/dhyey1946/employee-management-system.git
```

Navigate into the project:

```bash
cd employee-management-system
```

Run using Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, open the project in IntelliJ IDEA and run:

`EmployeeManagementSystemApplication.java`

Once the application starts, access:

```text
http://localhost:8080
```

For frontend development, start the backend on port 8080, then run `npm.cmd install` and `npm.cmd run dev` from `frontend/`. Open `http://localhost:5173`; Vite proxies `/api` calls to the backend. To serve the production React bundle from Spring Boot, run `npm.cmd run build` from `frontend/` first, then start the backend and open `http://localhost:8080`.

After one-time setup, sign in through the React app. Superusers, administrators, and employees get separate dashboards. Admins and superusers can search and manage employee accounts; only superusers can create/change admin roles or modify admin/superuser accounts. Employees can edit their own contact details. The server checks these permissions on each API request.

## Postman API Workflow

The employee API is ready to use without a frontend. Import [`postman/EMS-Postman-Collection.json`](postman/EMS-Postman-Collection.json) into Postman, then set the `superuserPassword` collection variable to a password with 10–72 characters.

Run the requests in this order:

1. **Create Initial Superuser** — run once for a new database.
2. **Login as Superuser** — saves the returned JWT to the `jwt` collection variable.
3. **Create Employee** — sends the JWT as a Bearer token and creates an `EMPLOYEE`.

The create employee request is `POST http://localhost:8080/api/employees`. Its JSON body requires `username`, `firstName`, `lastName`, `email`, `phone`, and `password`; `role` is optional and defaults to `EMPLOYEE`. Change the sample employee username, email, and phone before repeating the request because they must be unique. Only a superuser can create an `ADMIN`.

Start PostgreSQL and the application before sending requests. The database connection settings are loaded from `.env` or environment variables.

## Automated Tests

Run the automated integration tests with the Maven Wrapper:

```powershell
.\mvnw.cmd test
```

Tests use an in-memory H2 database and do not require PostgreSQL. They cover first-time setup, repeated setup rejection, employee creation and retrieval, password hashing, validation, and unauthenticated access. Login logic is not tested.

## Development and Collaboration

Contributions and suggestions are welcome.

1. Fork or clone the repository.
2. Create a separate feature branch.
3. Implement your changes.
4. Test your changes.
5. Submit a Pull Request for review.

## Future Enhancements

- Department management
- Designation management
- Advanced employee search and filtering
- Expanded role and permission management
- Improved dashboards
- API documentation
- Automated testing

## Author

**Dhyey Kavaiya**

GitHub: [@dhyey1946](https://github.com/dhyey1946)

**Vivek Patel**

GitHub: [@Vivekpatel60](https://github.com/Vivekpatel60)

## Repository

[Employee Management System – GitHub](https://github.com/dhyey1946/employee-management-system)

---

*This project is under active development.*
