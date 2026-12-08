# Custom Exceptions in EMS: Mentor Discussion Guide

## Short answer

The best place to **throw custom exceptions** is the **service layer**, when a business rule prevents an operation. The best place to **turn those exceptions into API responses** is one central `@RestControllerAdvice` class.

In this project, that means `EmployeeService` and `SetupService` decide when an operation cannot continue. Controllers should pass the request to a service, and a central handler should translate the reason into a clear message and the right HTTP status.

## What the project does today

Before this change, there were **no EMS-defined exception classes**. Services mostly threw Java's general `IllegalArgumentException` and `IllegalStateException` with a message. The first named exception, `EmployeeNotFoundException`, is now implemented for employee lookups, updates, and deletes. Other business failures still use the general exceptions, and some controllers catch those directly to build response maps. This has two drawbacks that remain for those cases:

1. A general exception does not clearly say what went wrong in code. For example, `IllegalArgumentException` is used for both a missing employee and a duplicate username.
2. Each controller has to decide how to format the same kind of error. Some service failures, such as missing employee lookups, are not caught by the controller and may become a generic server error.

The project also uses framework exceptions such as Spring Security's `UsernameNotFoundException` and JWT library exceptions. Those are not custom EMS exceptions.

## Recommended places in this project

| Situation | Where it happens now | Recommended exception | Why |
|---|---|---|---|
| Employee ID or username does not exist | `EmployeeService.getEmployee`, `getByUsername`, `update`, and `delete` | **Implemented:** `EmployeeNotFoundException` | `ApiExceptionHandler` returns a clear **404 Not Found** JSON response. |
| Username, email, or phone is already used | `EmployeeService.register` and `update` | **Implemented:** `DuplicateEmployeeDataException` | `ApiExceptionHandler` returns **409 Conflict**, meaning the request conflicts with existing data. |
| A role change is not allowed by an EMS business rule | `EmployeeService.register` and `update` | **Implemented:** `BusinessRuleViolationException` | `ApiExceptionHandler` returns **400 Bad Request** with an explanation. This represents a business rule; URL/role access is still controlled by Spring Security. |
| Initial setup is already complete or required setup state is missing | `SetupService.createSuperuser` | `SetupAlreadyCompletedException` for the completed case; an internal/state exception for broken configuration | A repeated setup request can return a useful **409 Conflict**. Missing internal configuration should be logged and treated as a server problem, not blamed on the user. |
| Username/password do not authenticate | `AuthService.login` | Keep the same public message; optionally use `InvalidCredentialsException` internally | A generic “Invalid username or password” response avoids revealing whether an account exists. The API should return **401 Unauthorized**. |

`EmployeeRequest` and the other request DTOs already use Jakarta validation annotations for basic input shape (for example, blank, size, and email checks). Keep those checks there. Use service exceptions for rules that need business or database knowledge, such as whether a username is already taken.

## Where they do *not* belong

Do not put employee or setup business exceptions in `SecurityConfig.java`. That class decides which URLs are public and which roles can use them. Spring Security handles authentication failures (not signed in) and authorization failures (signed in, but role is insufficient).

If the API later needs friendly JSON for those security failures, configure an `AuthenticationEntryPoint` for **401** and an `AccessDeniedHandler` for **403**. Those are security handlers, not employee-domain exceptions. A custom exception should not replace role checks in `SecurityConfig`.

Avoid throwing exceptions for normal outcomes, such as “no results” from a search. Return an empty list for those cases. Also avoid catching `Exception` broadly and returning its raw message: unexpected database or programming errors should not expose internal details to users.

## Suggested structure

```text
src/main/java/com/EMS/ems/
  exception/
    EmployeeNotFoundException.java
    DuplicateEmployeeDataException.java
    BusinessRuleViolationException.java
    ApiExceptionHandler.java
```

The service throws a meaningful type:

```java
throw new EmployeeNotFoundException("Employee was not found.");
```

The central handler maps that type to a response, for example:

```text
HTTP 404
{
  "message": "Employee was not found."
}
```

Similarly, duplicate data maps to **409**, invalid request fields map to **400**, and invalid credentials map to **401**. Keep response messages safe and helpful; do not return stack traces, SQL details, password values, or JWT contents.

For the browser setup form, errors need to be shown back on the Thymeleaf page. The current `SetupController` already catches setup errors and puts a message in the model. That can remain a separate browser-facing presentation path, even if the setup service starts throwing named exceptions. `@RestControllerAdvice` is for JSON API responses; it does not automatically render a friendly Thymeleaf page.

## A sensible implementation order

1. **Done:** Add `EmployeeNotFoundException` and use it for missing employee records in `EmployeeService`.
2. **Done:** Add `DuplicateEmployeeDataException` for duplicate username, email, and phone values.
3. **Done:** Add `BusinessRuleViolationException` for employee role restrictions.
4. **Done:** Add `ApiExceptionHandler`, which maps not-found, duplicate, and business-rule errors to HTTP 404, 409, and 400 respectively, with JSON `status` and `message` fields.
5. Next, add focused tests for these service rules and response status/body when testing is requested.

This first step is easy to demonstrate: request an employee ID that does not exist, and show that the API returns a clear 404 response instead of an unexpected server error.

## Important security observation from the project review

`SuperuserController.getAllEmployees()` currently returns `Employee` entities directly. The `Employee` entity includes the password hash field, so returning the entity risks exposing that field in JSON. This is not fixed by custom exceptions. The endpoint should return a response DTO that contains only fields safe for the caller. Mention this separately in the review; it is a response-design/security issue, not an exception-handling issue.

## Simple explanation for the mentor

> “Right now, the project uses general Java exceptions such as `IllegalArgumentException`. I recommend adding named exceptions for important business cases, starting with an employee not found. The service layer should throw that exception because it owns the employee lookup and business rule. A central API exception handler should convert it into a clear message and the correct HTTP status, such as 404. That avoids repeated try/catch code and makes errors easier to understand and test. `SecurityConfig` should still handle URL and role access; it is not where employee business exceptions belong.”

## One-line summary

**Service throws a meaningful business exception → central API handler returns a safe message and correct status → user or API client knows how to respond.**
