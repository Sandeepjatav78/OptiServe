-- =====================================================================
-- DANGER: deletes ALL OptiServe tables and data (the 8 schemas).
-- Use only to start again from zero, then re-run optiserve_full_schema.sql
-- (or restart the services so Flyway re-creates everything).
-- =====================================================================
DROP SCHEMA IF EXISTS auth, staff, task, engine, frontdesk, inventory, controlroom, notify CASCADE;
