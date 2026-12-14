# OptiServe – Database

All 8 microservices share **one PostgreSQL database** (the faculty database).
Each service owns its **own schema** inside it, and never reads another service's tables.

| Service | Port | Schema | Tables |
|---|---|---|---|
| auth-service | 8081 | `auth` | users, user_floors |
| staff-service | 8082 | `staff` | shifts, skills, employees, employee_skills, attendance |
| task-service | 8083 | `task` | task_templates, template_skills, tasks, task_history, escalations |
| engine-service | 8084 | `engine` | mode_weights, engine_settings, assignments, assignment_scores |
| frontdesk-service | 8085 | `frontdesk` | rooms, guests, bookings, service_requests, inspections |
| inventory-service | 8086 | `inventory` | vendors, items, floor_stock, internal_requests, vendor_orders |
| controlroom-service | 8087 | `controlroom` | energy_readings, maintenance_requests |
| notification-service | 8088 | `notify` | notifications |

**29 tables in total.**

## ⭐ Faculty database: everything in `public` (use this one)

The faculty database keeps project tables in the **`public`** schema, so use these files:

| File | Use |
|---|---|
| `optiserve_public_schema.sql` | Creates all 29 tables + seed data in `public`. Works with extensions that run one statement at a time. |
| `optional_floor_supervisor_rule.sql` | Optional database trigger: only a Floor Supervisor can have floors, max 2. Run its 2 blocks separately. (Without it, auth-service code checks this rule.) |
| `reset_public.sql` | Deletes only the 29 OptiServe tables from `public` (nothing else). |

Steps: connect to the faculty database → open `optiserve_public_schema.sql` → Run (nothing selected) →
refresh `public › Tables` – you should see 29 tables.

`application.properties` for this layout (every service): use `?currentSchema=public` in the URL and
`spring.flyway.enabled=false` (the tables are created by the script, not by Flyway).

The sections below describe the alternative layout (one schema per service).


## Files

| File | Use |
|---|---|
| `optiserve_full_schema.sql` | **One script that creates everything** (8 schemas, 29 tables, rules, seed data). Run it by hand. |
| `migrations/<schema>/V1__create_tables.sql` | Tables, keys, CHECK rules and indexes for one service (for Flyway) |
| `migrations/<schema>/V2__seed_data.sql` | Starting data for one service (for Flyway) |
| `reset_all.sql` | **Deletes everything** (all 8 schemas). Only to start again from zero. |

## Option A – run it by hand (VS Code PostgreSQL extension)

1. Connect to the faculty database.
2. Open `optiserve_full_schema.sql` and run the whole file.
3. Check it worked:
   ```sql
   SELECT table_schema, count(*) FROM information_schema.tables
   WHERE table_schema IN ('auth','staff','task','engine','frontdesk','inventory','controlroom','notify')
   GROUP BY table_schema ORDER BY 1;          -- 8 rows, 29 tables in total
   ```

Run it **once**. Running it again fails because the tables already exist
(nothing is changed – the whole script runs in one transaction).

## Option B – let each service create its own tables (Flyway)

Copy `migrations/<schema>/V1__create_tables.sql` and `V2__seed_data.sql` into that service's
`src/main/resources/db/migration/`. On first start Flyway creates the schema and tables,
and keeps a `flyway_schema_history` table inside the service's own schema.

`application.properties` (task-service example – change name, port and schema per service):
```properties
spring.application.name=task-service
server.port=8083

spring.config.import=optional:file:.env[.properties]
spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT:5432}/${DB_NAME}?currentSchema=task
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.hikari.maximum-pool-size=5
spring.datasource.hikari.minimum-idle=1

spring.flyway.enabled=true
spring.flyway.schemas=task
spring.flyway.default-schema=task
spring.flyway.create-schemas=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
```
If you already ran Option A, Flyway sees existing tables: keep `baseline-on-migrate=true` and set
`spring.flyway.baseline-version=2` so it does not try to create them again.

**Never commit the faculty username or password.** Keep them in a `.env` file listed in `.gitignore`.

## Seed data included

| Schema | Data |
|---|---|
| auth | First Super Admin – username `superadmin`, password `Admin@123` (**change it after the first login**) |
| staff | 3 shifts (Morning, Evening, Night) and 8 skills |
| task | 13 task templates and the skills each needs |
| engine | The 2 modes with their weights, and SKILL_PRIORITY as the active mode |
| frontdesk | 50 rooms (5 floors × 10; x01–x05 Standard, x06–x08 Deluxe, x09–x10 Suite) |

Fixed IDs that other services rely on: skill_id 1–8, template_id 1–13, room_no 101–510.

## Rules the database enforces

- Only a `FLOOR_SUPERVISOR` can have rows in `user_floors`, at most 2 (trigger).
- Floors are 1–5; every employee has exactly one `home_floor`.
- A task has a `room_no` **or** a `floor_no`, never both; it cannot start without an employee
  or complete before it starts.
- Mode weights must add up to 100; `engine_settings` has exactly one row;
  a manual override needs a reason.
- One open booking per room; check-out needs the room vacated, payment done and keys returned.
- One attendance row per employee per day; one energy reading per room per day.
- An internal request can only have `qty_approved` / a delivery task when ACCEPTED,
  and cannot approve more than was requested.
- A vendor order cannot receive more than ordered, and its stages happen in order.

Columns marked `-- <schema>.<table>.<column>` in the SQL are IDs from another service.
They have no foreign key (microservices); the service checks them through the other service's API.
