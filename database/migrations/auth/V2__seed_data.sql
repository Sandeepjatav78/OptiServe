-- First Super Admin login: username = superadmin, password = Admin@123
-- CHANGE THIS PASSWORD after the first login.
INSERT INTO users (user_id, username, full_name, email, phone, password_hash, role)
VALUES (1, 'superadmin', 'Aarav Kapoor', 'superadmin@optiserve.com', '9720000000',
        '$2a$10$q210cZp0Aavx2vQIRMvw8ez9tZZVd90.EXeG6OJFtHukeV37C9rB.', 'SUPER_ADMIN');

SELECT setval(pg_get_serial_sequence('users', 'user_id'), (SELECT MAX(user_id) FROM users));
