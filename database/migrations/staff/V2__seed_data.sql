INSERT INTO shifts (shift_id, name, start_time, end_time) VALUES
    (1, 'Morning Shift', '06:00', '14:00'),
    (2, 'Evening Shift', '14:00', '22:00'),
    (3, 'Night Shift',   '22:00', '06:00');

-- skill_id values are used by task.template_skills – keep them fixed
INSERT INTO skills (skill_id, name) VALUES
    (1, 'Cleaning'), (2, 'Laundry'), (3, 'Room Setup'), (4, 'Guest Service'),
    (5, 'Electrical'), (6, 'HVAC'), (7, 'Plumbing'), (8, 'Maintenance');

SELECT setval(pg_get_serial_sequence('shifts', 'shift_id'), (SELECT MAX(shift_id) FROM shifts));
SELECT setval(pg_get_serial_sequence('skills', 'skill_id'), (SELECT MAX(skill_id) FROM skills));
