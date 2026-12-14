# OptiServe – Sprint 2: Entity + DAO layer (console)

Plain Java 21 + JDBC on PostgreSQL. No annotations in the application code.

## Flow

```
Console menu  ->  DAO interface  ->  DAO impl (SQL)  ->  JdbcHelper  ->  PostgreSQL
```

## 1. Database settings

Create `application-local.properties` in this folder (git ignores it):

```
spring.datasource.url=jdbc:postgresql://<host>:5432/<database>?currentSchema=public
spring.datasource.username=<user>
spring.datasource.password=<password>
```

Or set the environment variables `DB_URL`, `DB_USER` and `DB_PASSWORD`.

## 2. Run (from this folder)

```
.\mvnw.cmd clean package
java -jar target\optiserve-0.0.1-SNAPSHOT.jar
```

The tests use a mocked database, so `clean package` needs no PostgreSQL.

## 3. Where things are

| Folder under `src/main/java/com/optiserve` | Content |
|---|---|
| `<service>/entity` | one class per table, plus its enums |
| `<service>/dao` | one interface per table |
| `<service>/dao/impl` | the SQL for that table |
| `common/db` | `DBConnection` (opens connections), `JdbcHelper` (the JDBC steps) |
| `console` | main menu and one menu per service |
