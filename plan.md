# OptiServe – Sprint Plan: Entity + DAO Layer (branch `bo_Dao`)

## 1. Sprint goal

Build the **Entity layer** and the **DAO layer** (interface + implementation class) for all
29 tables of the OptiServe database, and show them working through a **console (CLI) menu**
in the sprint review. Every push to `bo_Dao` is built and tested automatically by a
**Jenkins continuous integration (CI) pipeline**.

- One Maven project created with Spring Initializr.
- Talks to the faculty PostgreSQL database (all 29 tables are already created in the `public` schema).
- **No REST API, no controllers, no web server in this sprint.** The result is shown in the console.
- Next sprint: the same entities and DAOs move into the Spring Boot microservices.

## 2. Branch rules

- All work for this sprint happens on **`bo_Dao`**.
- This branch holds **only the backend Maven project**. Do **not** merge or copy the
  frontend (HTML / CSS / JS), wireframes, ERDs or other files from `main` or other branches.
- Push only when the team agrees a part is ready.
- **Never commit the database password.** See section 5.

## 3. In scope / out of scope

| In scope (this sprint) | Out of scope (next sprint) |
|---|---|
| 29 entity classes + enums | REST controllers / APIs |
| 29 DAO interfaces | Service layer, DTOs, validation |
| 29 DAO implementation classes (hand-written SQL) | Spring Security / JWT login |
| Console menus to demo every DAO | Splitting into 8 microservices + API gateway |
| Connection to the faculty DB via `application.properties` | Frontend integration |
| Unit tests for the DAO impl classes (JUnit 5 + Mockito) | Continuous deployment (CD) to a server |
| Jenkins CI pipeline (`Jenkinsfile`): build, test, package on every push | Docker images |

## 4. Project setup (Spring Initializr)

| Setting | Value |
|---|---|
| Project | Maven |
| Language | Java 17 |
| Spring Boot | latest stable 3.x |
| Group | `com.optiserve` |
| Artifact | `optiserve` |
| Packaging | Jar |
| Dependencies | **JDBC API**, **PostgreSQL Driver** (nothing else) |

Do **not** add Spring Web or Spring Data JPA. We use `JdbcTemplate` with our own SQL, not JPA.
Initializr adds `spring-boot-starter-test` automatically (JUnit 5 + Mockito); keep it, the CI tests use it.

## 5. Database connection (`application.properties`)

Keys needed (values are filled in locally, never committed):

```
spring.application.name=optiserve
spring.main.web-application-type=none          # console app, no web server
spring.main.banner-mode=off

spring.datasource.url=jdbc:postgresql://<host>:5432/<database>?currentSchema=public
spring.datasource.username=<user>
spring.datasource.password=${DB_PASSWORD}      # from an environment variable
spring.datasource.driver-class-name=org.postgresql.Driver

spring.datasource.hikari.maximum-pool-size=3
logging.level.root=WARN                         # keeps the console clean for the demo
optiserve.console.enabled=true                  # false in the test profile, so Jenkins never waits for input
```

Credential rules:
- The real password goes in an environment variable (`DB_PASSWORD`) or in a local, git-ignored file.
- Add `.env` and any local properties file to `.gitignore` before the first push.
- Before every push, check that no password is in the diff.

## 6. Folder structure

```
optiserve/
├── pom.xml
├── Jenkinsfile                                 CI pipeline (section 10)
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/optiserve/
    │   │   ├── OptiserveApplication.java          main class
    │   │   │
    │   │   ├── common/
    │   │   │   ├── enums/          Priority
    │   │   │   ├── exception/      DataAccessException (wraps SQL errors with a clear message)
    │   │   │   └── util/           ConsoleInput (read typed input), TablePrinter (print rows as a table)
    │   │   │
    │   │   ├── auth/           entity/  dao/  dao/impl/
    │   │   ├── staff/          entity/  dao/  dao/impl/
    │   │   ├── task/           entity/  dao/  dao/impl/
    │   │   ├── engine/         entity/  dao/  dao/impl/
    │   │   ├── frontdesk/      entity/  dao/  dao/impl/
    │   │   ├── inventory/      entity/  dao/  dao/impl/
    │   │   ├── controlroom/    entity/  dao/  dao/impl/
    │   │   ├── notification/   entity/  dao/  dao/impl/
    │   │   │
    │   │   └── console/
    │   │       ├── ConsoleRunner.java       starts the menu when the app runs (CommandLineRunner)
    │   │       ├── MainMenu.java
    │   │       └── menu/                    AuthMenu, StaffMenu, TaskMenu, EngineMenu,
    │   │                                    FrontDeskMenu, InventoryMenu, ControlRoomMenu,
    │   │                                    NotificationMenu
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/com/optiserve/
        │   ├── OptiserveApplicationTests.java
        │   ├── auth/dao/impl/        UserDaoImplTest, UserFloorDaoImplTest
        │   ├── staff/dao/impl/       ...DaoImplTest (one per DAO impl)
        │   ├── task/dao/impl/        ...
        │   ├── engine/dao/impl/      ...
        │   ├── frontdesk/dao/impl/   ...
        │   ├── inventory/dao/impl/   ...
        │   ├── controlroom/dao/impl/ ...
        │   └── notification/dao/impl/...
        └── resources/
            └── application-test.properties   test profile: console menu off, no real DB
```

Packages are split **by service** so that next sprint each package becomes its own microservice.

## 7. Entities (29 tables)

| Service package | Entity classes (table) | Enums |
|---|---|---|
| `auth` | User (`users`), UserFloor (`user_floors`) | Role |
| `staff` | Shift (`shifts`), Skill (`skills`), Employee (`employees`), EmployeeSkill (`employee_skills`), Attendance (`attendance`) | Designation, SkillLevel, AttendanceStatus |
| `task` | TaskTemplate (`task_templates`), TemplateSkill (`template_skills`), Task (`tasks`), TaskHistory (`task_history`), Escalation (`escalations`) | TemplateCategory, TaskSource, TaskAction, EscalationIssue |
| `engine` | ModeWeight (`mode_weights`), EngineSetting (`engine_settings`), Assignment (`assignments`), AssignmentScore (`assignment_scores`) | EngineMode, AssignmentType |
| `frontdesk` | Room (`rooms`), Guest (`guests`), Booking (`bookings`), ServiceRequest (`service_requests`), Inspection (`inspections`) | RoomType, RoomStatus, ProofType |
| `inventory` | Vendor (`vendors`), Item (`items`), FloorStock (`floor_stock`), InternalRequest (`internal_requests`), VendorOrder (`vendor_orders`) | Sector, Unit, Decision, OrderType |
| `controlroom` | EnergyReading (`energy_readings`), MaintenanceRequest (`maintenance_requests`) | – |
| `notification` | Notification (`notifications`) | – |
| `common` | – | Priority (LOW, MEDIUM, HIGH, CRITICAL) |

Entity rules:
- Plain Java class (POJO): private fields, no-arg constructor, getters/setters, `toString()`.
- One field per column, camelCase (`full_name` → `fullName`).
- Java types: `BIGINT`→`Long`, `INT`→`Integer`, `SMALLINT`→`Short`, `VARCHAR/TEXT`→`String`,
  `BOOLEAN`→`Boolean`, `DATE`→`LocalDate`, `TIME`→`LocalTime`, `TIMESTAMPTZ`→`OffsetDateTime`,
  `NUMERIC`→`BigDecimal`. Wrapper types are used so NULL columns can be `null`.
- Columns with a fixed list of values (CHECK ... IN) become Java enums, stored as text.
- Composite keys (`user_floors`, `employee_skills`, `template_skills`, `floor_stock`) are just
  two fields in the entity; the DAO takes both values.

## 8. DAO layer

For each table: **one interface** in `dao/` and **one class** in `dao/impl/`.

- The impl class is annotated `@Repository` and gets `JdbcTemplate` by constructor injection.
- All SQL is written by hand in the impl class (`INSERT`, `SELECT`, `UPDATE`, `DELETE`).
- Each impl has a `RowMapper` that turns one result row into one entity.
- `insert` uses `INSERT ... RETURNING *` so the saved object comes back with its new id,
  generated code (EMP001, TSK001, BK1001 ...) and timestamps.
- Codes, ids and `created_at` values are generated by the database, never by Java.
- Errors from PostgreSQL (e.g. a CHECK or UNIQUE constraint) are shown as a clear message, not a stack trace.

### Common methods (every DAO)

| Method | Purpose |
|---|---|
| `insert(entity)` | add a row, return the saved entity |
| `findById(id)` | one row as `Optional<Entity>` |
| `findAll()` | all rows |
| `update(entity)` | change a row, return true if updated |
| `deleteById(id)` | delete a row, return true if deleted |
| `count()` | number of rows |

### Extra methods per DAO

| DAO | Extra methods |
|---|---|
| UserDao | findByUsername, findByRole, setActive |
| UserFloorDao | findByUser, deleteAllForUser |
| ShiftDao | findByName |
| SkillDao | findByName |
| EmployeeDao | findByEmpCode, findByShift, findByHomeFloor, updateCurrentFloor |
| EmployeeSkillDao | findByEmployee, findBySkill |
| AttendanceDao | findByDate, findByEmployee |
| TaskTemplateDao | findByCategory |
| TemplateSkillDao | findByTemplate |
| TaskDao | findByTaskCode, findByEmployee, findOpen, findOverdue, assignEmployee, markStarted, markCompleted, updatePriority |
| TaskHistoryDao | findByTask |
| EscalationDao | findByTask |
| ModeWeightDao | (common methods only, key = mode) |
| EngineSettingDao | getSettings, changeMode |
| AssignmentDao | findByTask, findByEmployee |
| AssignmentScoreDao | (common methods only, key = assignment_id) |
| RoomDao | findByFloor, findByStatus, updateStatus |
| GuestDao | findByMobile |
| BookingDao | findByBookingCode, findOpen, findOpenByRoom, checkOut |
| ServiceRequestDao | findByBooking, linkTask |
| InspectionDao | findByRoom |
| VendorDao | findBySector |
| ItemDao | findByItemCode, findLowStock, adjustCentralQty |
| FloorStockDao | findByFloor, findByItem, updateQty |
| InternalRequestDao | findPending, findByFloor, accept, reject, linkDeliveryTask |
| VendorOrderDao | findByVendor, findByItem, markVendorAssigned, markProcessing, markDelivered |
| EnergyReadingDao | findByDate, findByRoom, findOverThreshold |
| MaintenanceRequestDao | findByRoom, linkTask |
| NotificationDao | findByUser, findUnreadByUser, markRead, markAllRead |

## 9. Console (sprint review demo)

```
Console menu  →  DAO interface  →  DAO impl (SQL)  →  PostgreSQL (public)  →  result printed as a table
```

- `ConsoleRunner` (a `CommandLineRunner`) opens the main menu when the app starts.
- Main menu: `1 Auth  2 Staff  3 Task  4 Engine  5 Front Desk  6 Inventory  7 Control Room  8 Notification  9 DB summary  0 Exit`.
- Each service menu lists its tables; each table offers:
  `List all · Find by id · Add · Update · Delete · (extra methods of that DAO) · Back`.
- Input is typed and checked (numbers, dates `yyyy-mm-dd`, y/n, enums shown as a numbered list).
- Results are printed as a text table. Errors are printed as one clear line.
- "DB summary" prints the row count of all 29 tables (proves the connection works).

### Demo script for the faculty

1. Start the app → DB summary shows all 29 tables and the seed data (50 rooms, 13 templates, 8 skills, 3 shifts, 2 modes, superadmin).
2. Staff: add an employee → code `EMP001` is generated; add skills and attendance.
3. Front desk: add a guest, check in a booking (`BK1001`), try a second open booking for the same room → refused by the DB.
4. Task: create a task (`TSK001`), assign the employee, start, complete → shown in task list and history.
5. Engine: show mode weights, switch the active mode, save an assignment with its 5 scores.
6. Inventory: add a vendor and item, raise an internal request, accept it, create a vendor order and move it through its stages.
7. Control room: add an energy reading over the threshold → appears in "over threshold"; raise a maintenance request.
8. Notification: add a notification, list unread, mark read.

## 10. Continuous integration with Jenkins

Goal: every push to `bo_Dao` is automatically checked out, compiled, tested and packaged by
Jenkins, so a broken build is seen at once and a ready jar is always available.

### 10.1 Pipeline (`Jenkinsfile` in the project root, declarative pipeline)

```
Push to bo_Dao ──► Jenkins ──► Checkout ──► Build ──► Unit Test ──► Package ──► (DB Smoke Test) ──► Result
```

| Stage | What it does | Command |
|---|---|---|
| Checkout | Gets the latest code of `bo_Dao` from GitHub | `checkout scm` |
| Build | Compiles all code | `mvn -B clean compile` |
| Unit Test | Runs all JUnit tests, no real DB needed | `mvn -B test` |
| Package | Builds the runnable jar (tests already ran) | `mvn -B package -DskipTests` |
| DB Smoke Test *(optional)* | Runs the app once against the faculty DB and checks all 29 tables are reachable | `java -jar target/optiserve-*.jar --spring.profiles.active=smoke` |

`post` section of the pipeline:
- **always:** publish test results (`junit 'target/surefire-reports/*.xml'`).
- **success:** archive the jar (`archiveArtifacts 'target/*.jar'`).
- **failure:** mark the build red; the team fixes it before pushing anything else.

### 10.2 Tests that run in CI

- **DAO unit tests** (`src/test/.../dao/impl/*DaoImplTest`): JUnit 5 + Mockito.
  `JdbcTemplate` is mocked, so tests check that each DAO method calls the right SQL with the
  right parameters and that each `RowMapper` builds the entity correctly. No database needed,
  so they run on any Jenkins machine.
- **Context test** (`OptiserveApplicationTests`): starts Spring with the `test` profile.
  In that profile the console menu is switched off (`ConsoleRunner` only runs when
  `optiserve.console.enabled=true`), so the build never waits for keyboard input.
- Minimum: one test class per DAO impl, covering `insert`, `findById`, `findAll` and at least one extra method.

### 10.3 Jenkins setup (one time)

| Item | Setting |
|---|---|
| Jenkins plugins | Pipeline, Git, GitHub, JUnit, Credentials Binding (installed by default with "suggested plugins") |
| Global tools (Manage Jenkins → Tools) | JDK 17 named `jdk17`, Maven 3.9 named `maven3` (used in the `tools {}` block of the Jenkinsfile) |
| GitHub access | Credential (Personal Access Token) with id `github-token`, if the repo is private |
| DB credential (only for the smoke test) | "Username with password" credential with id `optiserve-db`; the Jenkinsfile reads it with `withCredentials` and passes it as `DB_USER` / `DB_PASSWORD` environment variables. Never written in the Jenkinsfile. |
| Job | New Item → **Pipeline** → "Pipeline script from SCM" → Git → repo URL → branch `*/bo_Dao` → script path `Jenkinsfile` |
| Trigger | GitHub webhook (`http://<jenkins>/github-webhook/`, "GitHub hook trigger for GITScm polling"), or if Jenkins is not reachable from GitHub: **Poll SCM** `H/5 * * * *` (checks every 5 minutes) |

Note: the faculty DB is on the college network. The DB smoke-test stage only works if the
Jenkins machine is on that network. If it is not, keep that stage disabled
(`when { expression { params.RUN_DB_SMOKE } }`, default false); the other stages need no DB.

### 10.4 CI rules for the team

- Run `mvn clean test` locally before every push.
- Never push to `bo_Dao` while the last Jenkins build is red, unless the push fixes it.
- Every new DAO comes with its test class in the same push.
- Show the Jenkins dashboard (stage view, test report, archived jar) in the sprint review.

## 11. Tasks / order of work

| # | Task | Done when |
|---|---|---|
| 1 | Create project from Spring Initializr, set `application.properties`, add `.gitignore` | App starts and connects to the DB |
| 2 | Add `Jenkinsfile` (Checkout, Build, Unit Test, Package) and create the Jenkins job | First green build in Jenkins |
| 3 | `common` package (exception, Priority, ConsoleInput, TablePrinter) | Compiles, CI green |
| 4 | Entities + enums for all 8 packages | 29 entities compile, CI green |
| 5 | DAO interfaces for all 29 tables | Compile, CI green |
| 6 | DAO impl classes with SQL and RowMappers + one unit test class per DAO | Every method runs against the DB, all tests pass in Jenkins |
| 7 | Console: runner, main menu, 8 service menus (runner off in `test` profile) | Every DAO method reachable from the menu, CI green |
| 8 | Test each table from the console: add, list, find, update, delete + extra methods | No errors; constraint errors show clear messages |
| 9 | Optional DB smoke-test stage in Jenkins (if Jenkins can reach the faculty DB) | Stage green |
| 10 | Rehearse the demo script (console + Jenkins dashboard) | Review-ready |

Suggested split among the team: one or two service packages per person (entity + DAO + tests +
menu for that package), with `common`, `console/MainMenu` and the `Jenkinsfile` done first by one person.

## 12. Definition of done

- Project builds with `mvn clean package` with no errors.
- All 29 entities, 29 DAO interfaces and 29 DAO impl classes exist and follow the rules above.
- Every DAO impl has a unit test class; all tests pass.
- Jenkins pipeline runs on every push to `bo_Dao`; the latest build is **green** and the jar is archived.
- Every DAO method can be run from the console and returns the correct data from the faculty DB.
- No password or secret is committed (not in code, properties or the Jenkinsfile).
- The demo script runs from start to end without errors.

## 13. Next sprint (preview)

- Split the packages into 8 Spring Boot microservices + API gateway.
- Add the service layer, DTOs and REST controllers on top of these DAOs.
- Add login with Spring Security.
- Extend the Jenkins pipeline to build all microservices (one stage per service).
