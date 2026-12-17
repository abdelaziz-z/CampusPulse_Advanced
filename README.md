# CampusPulse (Spring Boot version)

A campus events website: students find and register for events, organizers create events and take
attendance, and admins approve events and manage users.

This is the Spring Boot remake of our original PHP project, built for
**CCS2304 / CS244 Advanced Programming Applications**.

## Technologies

| Required | Where it is used |
|---|---|
| Spring Boot 4.2 (Java 21) | `CampusPulseApplication.java` starts everything |
| Spring Web + Spring MVC | `controller/` package (the **C**), `templates/` (the **V**), `model/` (the **M**) |
| Spring Data JPA | `repository/` package, entities in `model/` |
| MySQL | database `campus_pulse_spring` (created automatically) |
| Thymeleaf | `src/main/resources/templates/` |
| Git | this repository |

Bonus tasks done: **all four** - email (`EmailService`), Spring Security form login (`SecurityConfig`),
cookies (theme, recently viewed, remember-me), multithreading (`@Async` email pool + `@Scheduled` reminder job).

## How to run

1. Start **MySQL** in the XAMPP Control Panel (default user `root`, no password).
2. Open the project in Eclipse: *File > Import > Maven > Existing Maven Projects* and pick this folder.
3. Right-click `src/main/java/com/campuspulse/CampusPulseApplication.java` > *Run As > Java Application*.
4. Open <http://localhost:8081>.

The first start creates the database and tables and fills them with demo data.

From a terminal instead: `mvnw spring-boot:run` (needs internet the first time).

## Demo accounts

All demo accounts use the password `Password123`.

| Role | Email |
|---|---|
| Admin | admin@campuspulse.edu |
| Organizer | organizer@campuspulse.edu (also layla.m@campuspulse.edu) |
| Student | student@campuspulse.edu (also youssef@, mariam@, karim@, nour@, hana@ ...) |
| Deactivated student | tarek@campuspulse.edu (login is refused) |

## Project structure

```
src/main/java/com/campuspulse/
  config/       SecurityConfig, AsyncConfig, WebConfig, DataSeeder
  controller/   one controller per area (Home, Event, Auth, Student, Organizer, Admin, Profile, Account, Theme)
  dto/          form classes with validation annotations
  exception/    BusinessException, NotFoundException
  model/        JPA entities (User, Event, Category, Registration, Message, ActivityLog) + enums
  repository/   Spring Data JPA interfaces
  security/     login/logout handlers, SecurityUser, session check interceptor
  service/      business logic (users, events, registrations, emails, reminders, reports, history)
  validation/   custom @EndAfterStart annotation
src/main/resources/
  application.properties   database, session, mail and scheduler settings
  templates/               Thymeleaf pages
  static/                  CSS and JavaScript
database/schema.sql        the database schema
docs/                      step-by-step guide (PDF)
```

## Sending real emails (optional)

By default emails are printed in the console. To send real ones with Gmail, create an
*App password* in your Google account, then in `application.properties` set `app.mail.enabled=true`
and fill in the `spring.mail.*` lines.
