<<<<<<< HEAD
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
| Thymeleaf | Server-side UI templates |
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
- Secure application endpoints

*Features are being developed and expanded.*

## Project Structure

```text
employee-management-system/
│
├── .mvn/
│   └── wrapper/
│
├── src/
│   ├── main/
│   │   ├── java/com/dhyey/ems/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
└── pom.xml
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

Create a PostgreSQL database named:

```sql
CREATE DATABASE ems_database;
```

Configure your local PostgreSQL connection in `src/main/resources/application.properties`.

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

## Repository

[Employee Management System – GitHub](https://github.com/dhyey1946/employee-management-system)

---

*This project is under active development.*
=======
# employee-management-system
Spring Boot Employee Management System REST API
>>>>>>> a41ad94c9432f0748fb37575c13ad80775639f0d
