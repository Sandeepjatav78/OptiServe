-- =====================================================================
-- OptiServe - sample data for all 29 tables (public schema)
--
-- Run AFTER optiserve_public_schema.sql, the whole file, from top to bottom.
-- The schema script already fills shifts, skills, task_templates, template_skills,
-- mode_weights, engine_settings, rooms and the superadmin user.
--
-- * Links are found by natural keys (username, email, mobile, name), never by fixed ids.
-- * Safe to run again: rows that already exist are skipped.
-- * Sample users all have the password  Admin@123  (demo only).
-- * Sample tasks end with "(sample)" in their description.
-- =====================================================================

SET search_path TO public;

-- ---------------------------------------------------------------------
-- 1. users  and  user_floors
-- ---------------------------------------------------------------------
INSERT INTO users (username, full_name, email, phone, password_hash, role)
SELECT v.username, v.full_name, v.username || '@optiserve.com', v.phone,
       '$2a$10$q210cZp0Aavx2vQIRMvw8ez9tZZVd90.EXeG6OJFtHukeV37C9rB.', v.role
FROM (VALUES
    ('staffmanager',     'Nisha Bhatt',    '9720000001', 'STAFF_MANAGER'),
    ('receptionist',     'Isha Malhotra',  '9720000002', 'RECEPTIONIST'),
    ('floorsupervisor',  'Rahul Sharma',   '9720000003', 'FLOOR_SUPERVISOR'),
    ('floorsupervisor2', 'Meera Iyer',     '9720000004', 'FLOOR_SUPERVISOR'),
    ('floorsupervisor3', 'Arjun Reddy',    '9720000005', 'FLOOR_SUPERVISOR'),
    ('inventorymanager', 'Farhan Qureshi', '9720000006', 'INVENTORY_MANAGER'),
    ('controlroom',      'Tara Menon',     '9720000007', 'CONTROL_ROOM')
) AS v(username, full_name, phone, role)
ON CONFLICT DO NOTHING;

INSERT INTO user_floors (user_id, floor_no)
SELECT u.user_id, v.floor_no
FROM (VALUES ('floorsupervisor', 1), ('floorsupervisor', 2),
             ('floorsupervisor2', 3), ('floorsupervisor2', 4),
             ('floorsupervisor3', 5)) AS v(username, floor_no)
JOIN users u ON u.username = v.username
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- 2. employees, employee_skills, attendance
-- ---------------------------------------------------------------------
INSERT INTO employees (full_name, email, phone, designation, shift_id, home_floor, current_floor)
SELECT v.full_name, v.email, v.phone, v.designation, s.shift_id, v.home_floor, v.home_floor
FROM (VALUES
    ('Priya Singh',  'priya.singh@optiserve.com',  '9810000001', 'HOUSEKEEPING_ATTENDANT', 'Morning Shift', 1),
    ('Amit Patil',   'amit.patil@optiserve.com',   '9810000002', 'HOUSEKEEPING_ATTENDANT', 'Morning Shift', 2),
    ('Sneha Patel',  'sneha.patel@optiserve.com',  '9810000003', 'HOUSEKEEPING_ATTENDANT', 'Evening Shift', 3),
    ('Karan Mehta',  'karan.mehta@optiserve.com',  '9810000004', 'LAUNDRY_ATTENDANT',      'Morning Shift', 2),
    ('Neha Verma',   'neha.verma@optiserve.com',   '9810000005', 'ROOM_ATTENDANT',         'Morning Shift', 1),
    ('Raj Kumar',    'raj.kumar@optiserve.com',    '9810000006', 'ELECTRICIAN',            'Morning Shift', 2),
    ('Anjali Desai', 'anjali.desai@optiserve.com', '9810000007', 'HVAC_TECHNICIAN',        'Evening Shift', 3),
    ('Vikram Rao',   'vikram.rao@optiserve.com',   '9810000008', 'MAINTENANCE_TECHNICIAN', 'Evening Shift', 4),
    ('Pooja Nair',   'pooja.nair@optiserve.com',   '9810000009', 'ROOM_ATTENDANT',         'Evening Shift', 3),
    ('Sanjay Gupta', 'sanjay.gupta@optiserve.com', '9810000010', 'ELECTRICIAN',            'Night Shift',   4),
    ('Kavita Joshi', 'kavita.joshi@optiserve.com', '9810000011', 'HOUSEKEEPING_ATTENDANT', 'Night Shift',   5),
    ('Rohit Das',    'rohit.das@optiserve.com',    '9810000012', 'MAINTENANCE_TECHNICIAN', 'Night Shift',   5)
) AS v(full_name, email, phone, designation, shift_name, home_floor)
JOIN shifts s ON s.name = v.shift_name
ON CONFLICT DO NOTHING;

INSERT INTO employee_skills (employee_id, skill_id, skill_level)
SELECT e.employee_id, s.skill_id, v.skill_level
FROM (VALUES
    ('priya.singh',  'Cleaning',      'PRIMARY'), ('priya.singh',  'Laundry',     'SECONDARY'),
    ('amit.patil',   'Cleaning',      'PRIMARY'), ('amit.patil',   'Room Setup',  'SECONDARY'),
    ('sneha.patel',  'Cleaning',      'PRIMARY'), ('sneha.patel',  'Laundry',     'SECONDARY'),
    ('karan.mehta',  'Laundry',       'PRIMARY'), ('karan.mehta',  'Cleaning',    'SECONDARY'),
    ('neha.verma',   'Room Setup',    'PRIMARY'), ('neha.verma',   'Guest Service', 'PRIMARY'),
    ('raj.kumar',    'Electrical',    'PRIMARY'), ('raj.kumar',    'Maintenance', 'SECONDARY'),
    ('anjali.desai', 'HVAC',          'PRIMARY'), ('anjali.desai', 'Electrical',  'SECONDARY'),
    ('vikram.rao',   'Plumbing',      'PRIMARY'), ('vikram.rao',   'Maintenance', 'PRIMARY'),
    ('pooja.nair',   'Guest Service', 'PRIMARY'), ('pooja.nair',   'Room Setup',  'PRIMARY'),
    ('sanjay.gupta', 'Electrical',    'PRIMARY'),
    ('kavita.joshi', 'Cleaning',      'PRIMARY'),
    ('rohit.das',    'Maintenance',   'PRIMARY'), ('rohit.das',    'HVAC',        'SECONDARY')
) AS v(mail, skill_name, skill_level)
JOIN employees e ON e.email = v.mail || '@optiserve.com'
JOIN skills s ON s.name = v.skill_name
ON CONFLICT DO NOTHING;

-- Today's attendance for the sample employees
INSERT INTO attendance (employee_id, att_date, status, marked_by)
SELECT e.employee_id, CURRENT_DATE,
       CASE e.email WHEN 'sanjay.gupta@optiserve.com' THEN 'ABSENT'
                    WHEN 'kavita.joshi@optiserve.com' THEN 'LEAVE'
                    ELSE 'PRESENT' END,
       (SELECT user_id FROM users WHERE username = 'staffmanager')
FROM employees e
WHERE e.email LIKE '%@optiserve.com'
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- 3. guests  and  bookings
-- ---------------------------------------------------------------------
INSERT INTO guests (full_name, mobile, proof_type, id_number)
VALUES
    ('John Smith',   '9830000001', 'PASSPORT',        'P500001'),
    ('Sarah Lee',    '9830000002', 'AADHAAR_CARD',    'ID100002'),
    ('Michael Brown','9830000003', 'DRIVING_LICENSE', 'DL100003'),
    ('Emily Clark',  '9830000004', 'PASSPORT',        'P500004'),
    ('David Wilson', '9830000005', 'VOTER_ID',        'V100005'),
    ('Olivia Taylor','9830000006', 'AADHAAR_CARD',    'ID100006'),
    ('James Walker', '9830000007', 'PASSPORT',        'P500007'),
    ('Sophia Martin','9830000008', 'AADHAAR_CARD',    'ID100008')
ON CONFLICT DO NOTHING;

-- Guests still staying (skipped if the room already has an open booking)
INSERT INTO bookings (guest_id, room_no, check_in_date, nights, checked_in_by)
SELECT g.guest_id, v.room_no, CURRENT_DATE - v.days_ago, v.nights,
       (SELECT user_id FROM users WHERE username = 'receptionist')
FROM (VALUES ('9830000001', 101, 1, 3), ('9830000002', 203, 2, 4), ('9830000003', 305, 0, 2),
             ('9830000004', 402, 1, 2), ('9830000005', 208, 3, 5)) AS v(mobile, room_no, days_ago, nights)
JOIN guests g ON g.mobile = v.mobile
WHERE NOT EXISTS (SELECT 1 FROM bookings b WHERE b.room_no = v.room_no AND b.checkout_date IS NULL);

-- Guests who have checked out
INSERT INTO bookings (guest_id, room_no, check_in_date, nights, checkout_date,
                      room_vacated, payment_completed, keys_returned, checked_in_by, checked_out_by)
SELECT g.guest_id, v.room_no, CURRENT_DATE - v.days_ago, v.nights, CURRENT_DATE - v.days_ago + v.nights,
       TRUE, TRUE, TRUE, u.user_id, u.user_id
FROM (VALUES ('9830000006', 102, 2, 2), ('9830000007', 204, 3, 3), ('9830000008', 108, 6, 3))
     AS v(mobile, room_no, days_ago, nights)
JOIN guests g ON g.mobile = v.mobile
CROSS JOIN (SELECT user_id FROM users WHERE username = 'receptionist') u
WHERE NOT EXISTS (SELECT 1 FROM bookings b WHERE b.guest_id = g.guest_id AND b.room_no = v.room_no);

UPDATE rooms SET status = 'OCCUPIED'           WHERE room_no IN (101, 203, 305, 402, 208) AND status = 'AVAILABLE';
UPDATE rooms SET status = 'INSPECTION_PENDING' WHERE room_no = 102 AND status = 'AVAILABLE';
UPDATE rooms SET status = 'CLEANING'           WHERE room_no = 204 AND status = 'AVAILABLE';

-- ---------------------------------------------------------------------
-- 4. service_requests  (task_id is linked in step 9)
-- ---------------------------------------------------------------------
INSERT INTO service_requests (booking_id, template_id, priority, description, created_by)
SELECT b.booking_id, t.template_id, v.priority, v.description,
       (SELECT user_id FROM users WHERE username = 'receptionist')
FROM (VALUES (101, 'Amenity Delivery', 'MEDIUM', 'Two extra towels requested'),
             (203, 'Laundry Pickup',   'LOW',    'Laundry bag ready for pickup'))
     AS v(room_no, template_name, priority, description)
JOIN bookings b ON b.room_no = v.room_no AND b.checkout_date IS NULL
JOIN task_templates t ON t.name = v.template_name
WHERE NOT EXISTS (SELECT 1 FROM service_requests s WHERE s.description = v.description);

-- ---------------------------------------------------------------------
-- 5. inspections
-- ---------------------------------------------------------------------
INSERT INTO inspections (room_no, missing_towels, missing_toiletries, damaged_bedsheet,
                         minibar_refill, maintenance_issue, remarks, inspected_by)
SELECT v.room_no, v.towels, v.toiletries, v.bedsheet, v.minibar, v.maintenance, v.remarks, u.user_id
FROM (VALUES
    (102, TRUE,  FALSE, FALSE, FALSE, FALSE, 'Two towels missing after check-out', 'floorsupervisor'),
    (402, FALSE, FALSE, FALSE, FALSE, TRUE,  'Bathroom tap is leaking',            'floorsupervisor2'),
    (108, FALSE, TRUE,  FALSE, TRUE,  FALSE, 'Toiletries and minibar to refill',   'floorsupervisor')
) AS v(room_no, towels, toiletries, bedsheet, minibar, maintenance, remarks, username)
JOIN users u ON u.username = v.username
WHERE NOT EXISTS (SELECT 1 FROM inspections i WHERE i.remarks = v.remarks);

-- ---------------------------------------------------------------------
-- 6. vendors, items, floor_stock
-- ---------------------------------------------------------------------
INSERT INTO vendors (name, sector, contact_person, phone, lead_days)
VALUES
    ('LinenCraft Textiles', 'LINEN',             'Sara Thomas',   '9840000001', 4),
    ('PureNest Toiletries', 'TOILETRIES',        'Asha Kulkarni', '9840000002', 2),
    ('SparkClean Supplies', 'CLEANING_SUPPLIES', 'Vinod Shetty',  '9840000003', 2)
ON CONFLICT DO NOTHING;

INSERT INTO items (name, category, unit, central_qty, min_threshold, floor_par_level)
SELECT v.name, v.category, v.unit, v.central_qty, v.min_threshold, v.floor_par
FROM (VALUES
    ('Bath Towel',    'LINEN',             'NOS',    150, 50, 10),
    ('Bed Sheet',     'LINEN',             'NOS',     25, 30,  6),
    ('Pillow Cover',  'LINEN',             'NOS',     90, 40,  8),
    ('Toiletry Kit',  'TOILETRIES',        'NOS',     14, 30,  6),
    ('Hand Soap',     'TOILETRIES',        'NOS',      6, 20,  4),
    ('Shampoo',       'TOILETRIES',        'NOS',     60, 25,  5),
    ('Floor Cleaner', 'CLEANING_SUPPLIES', 'LITRES', 100, 40,  8),
    ('Glass Cleaner', 'CLEANING_SUPPLIES', 'LITRES',  30, 15,  3)
) AS v(name, category, unit, central_qty, min_threshold, floor_par)
WHERE NOT EXISTS (SELECT 1 FROM items i WHERE i.name = v.name);

-- Every item on every floor, some below the par level
INSERT INTO floor_stock (item_id, floor_no, qty)
SELECT i.item_id, f.floor_no, GREATEST(0, i.floor_par_level - ((i.item_id + f.floor_no) % 4)::int)
FROM items i
CROSS JOIN generate_series(1, 5) AS f(floor_no)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- 7. internal_requests  (delivery_task_id is linked in step 9)
-- ---------------------------------------------------------------------
INSERT INTO internal_requests (item_id, qty_requested, floor_no, reason, inspection_id, requested_by,
                               decision, qty_approved, decided_by, decided_at)
SELECT i.item_id, v.qty, v.floor_no, v.reason,
       (SELECT inspection_id FROM inspections WHERE remarks = v.inspection_remarks LIMIT 1),
       req.user_id, v.decision, v.qty_approved,
       CASE WHEN v.decision IS NOT NULL THEN dec.user_id END,
       CASE WHEN v.decision IS NOT NULL THEN now() END
FROM (VALUES
    ('Bath Towel',   10, 1, 'Replace missing towels of room 102', 'Two towels missing after check-out', 'floorsupervisor',  'ACCEPTED', 10),
    ('Toiletry Kit',  8, 3, 'Floor 3 trolley refill',             NULL,                                 'floorsupervisor2', 'ACCEPTED',  6),
    ('Bed Sheet',     6, 5, 'Spare sheets for floor 5',           NULL,                                 'floorsupervisor3', NULL,      NULL::int),
    ('Hand Soap',    20, 2, 'Extra soap for floor 2',             NULL,                                 'floorsupervisor',  'REJECTED', NULL)
) AS v(item_name, qty, floor_no, reason, inspection_remarks, username, decision, qty_approved)
JOIN items i ON i.name = v.item_name
JOIN users req ON req.username = v.username
CROSS JOIN (SELECT user_id FROM users WHERE username = 'inventorymanager') dec
WHERE NOT EXISTS (SELECT 1 FROM internal_requests r WHERE r.reason = v.reason);

-- ---------------------------------------------------------------------
-- 8. energy_readings  and  maintenance_requests  (task_id is linked in step 9)
-- ---------------------------------------------------------------------
INSERT INTO energy_readings (room_no, reading_date, consumption_kwh, threshold_kwh, remarks, recorded_by)
SELECT v.room_no, CURRENT_DATE - v.days_ago, v.kwh, v.threshold, v.remarks,
       (SELECT user_id FROM users WHERE username = 'controlroom')
FROM (VALUES
    (305, 0, 520.0, 450.0, 'AC running continuously'),
    (208, 0, 455.0, 400.0, 'Above limit, to be checked'),
    (101, 0, 298.0, 400.0, NULL),
    (203, 0, 254.0, 400.0, NULL),
    (402, 1, 388.0, 400.0, NULL),
    (108, 1, 188.0, 350.0, NULL)
) AS v(room_no, days_ago, kwh, threshold, remarks)
ON CONFLICT DO NOTHING;

INSERT INTO maintenance_requests (room_no, template_id, priority, description, reading_id, inspection_id, raised_by)
SELECT v.room_no, t.template_id, v.priority, v.description,
       CASE WHEN v.source = 'ENERGY' THEN
            (SELECT reading_id FROM energy_readings WHERE room_no = v.room_no AND consumption_kwh > threshold_kwh
             ORDER BY reading_date DESC LIMIT 1) END,
       CASE WHEN v.source = 'INSPECTION' THEN
            (SELECT inspection_id FROM inspections WHERE room_no = v.room_no AND maintenance_issue LIMIT 1) END,
       u.user_id
FROM (VALUES
    (305, 'HVAC Repair',       'HIGH',   'AC is using too much power',   'ENERGY',     'controlroom'),
    (402, 'Plumbing Repair',   'MEDIUM', 'Leaking bathroom tap',         'INSPECTION', 'floorsupervisor2'),
    (108, 'Electrical Repair', 'MEDIUM', 'Bedside lamp is not working',  'MANUAL',     'controlroom')
) AS v(room_no, template_name, priority, description, source, username)
JOIN task_templates t ON t.name = v.template_name
JOIN users u ON u.username = v.username
WHERE NOT EXISTS (SELECT 1 FROM maintenance_requests m WHERE m.description = v.description);

-- ---------------------------------------------------------------------
-- 9. tasks, then link them to the requests that caused them
--    Times are "minutes ago". assigned = NULL means the task is waiting.
-- ---------------------------------------------------------------------
INSERT INTO tasks (template_id, priority, source, source_ref, room_no, floor_no, description,
                   assigned_employee_id, created_by, created_at, due_at, started_at, completed_at, completion_remarks)
SELECT t.template_id, v.priority, v.source,
       CASE v.source
            WHEN 'CHECK_OUT' THEN (SELECT booking_code FROM bookings
                                   WHERE room_no = v.room_no AND checkout_date IS NOT NULL ORDER BY booking_id DESC LIMIT 1)
            WHEN 'SERVICE_REQUEST' THEN (SELECT request_code FROM service_requests WHERE description = v.ref LIMIT 1)
            WHEN 'MAINTENANCE' THEN (SELECT request_code FROM maintenance_requests WHERE description = v.ref LIMIT 1)
            WHEN 'INTERNAL_REQUEST' THEN (SELECT request_code FROM internal_requests WHERE reason = v.ref LIMIT 1)
       END,
       v.room_no, v.floor_no, v.description || ' (sample)', e.employee_id, u.user_id,
       now() - make_interval(mins => v.created_ago),
       now() - make_interval(mins => v.created_ago) + make_interval(mins => v.allowed),
       now() - make_interval(mins => v.started_ago),
       now() - make_interval(mins => v.completed_ago),
       v.remarks
FROM (VALUES
    ('Room Cleaning',     'MEDIUM', 'CHECK_OUT',        NULL,                                 102,  NULL::int, 'Clean room 102 after check-out',  'priya.singh',  'receptionist',     180, 120,  170,       140,       'Room cleaned'),
    ('Room Cleaning',     'MEDIUM', 'CHECK_OUT',        NULL,                                 204,  NULL,      'Clean room 204 after check-out',  'amit.patil',   'receptionist',      40, 120,   20,       NULL::int, NULL),
    ('Amenity Delivery',  'MEDIUM', 'SERVICE_REQUEST',  'Two extra towels requested',         101,  NULL,      'Deliver towels to room 101',      'neha.verma',   'receptionist',      15, 120,  NULL::int, NULL,      NULL),
    ('Laundry Pickup',    'LOW',    'SERVICE_REQUEST',  'Laundry bag ready for pickup',       203,  NULL,      'Collect laundry from room 203',   'karan.mehta',  'receptionist',     200, 240,  180,       160,       'Sent to laundry'),
    ('HVAC Repair',       'HIGH',   'MAINTENANCE',      'AC is using too much power',         305,  NULL,      'Check the AC of room 305',        'anjali.desai', 'controlroom',       50,  60,   30,       NULL,      NULL),
    ('Plumbing Repair',   'MEDIUM', 'MAINTENANCE',      'Leaking bathroom tap',               402,  NULL,      'Fix the tap in room 402',         'vikram.rao',   'floorsupervisor2',  25, 120,  NULL,      NULL,      NULL),
    ('Electrical Repair', 'MEDIUM', 'MAINTENANCE',      'Bedside lamp is not working',        108,  NULL,      'Repair the lamp in room 108',     'raj.kumar',    'controlroom',      300, 120,  290,       260,       'Lamp replaced'),
    ('Stock Delivery',    'MEDIUM', 'INTERNAL_REQUEST', 'Replace missing towels of room 102', NULL, 1,         'Deliver towels to floor 1',       'pooja.nair',   'inventorymanager', 120, 120,  110,        95,       'Delivered'),
    ('Stock Delivery',    'MEDIUM', 'INTERNAL_REQUEST', 'Floor 3 trolley refill',             NULL, 3,         'Deliver toiletry kits to floor 3','neha.verma',   'inventorymanager',  10, 120,  NULL,      NULL,      NULL),
    ('Linen Change',      'HIGH',   'MANUAL',           NULL,                                 301,  NULL,      'Change the linen of room 301',    'sneha.patel',  'floorsupervisor2', 150,  60,  NULL,      NULL,      NULL),
    ('Deep Cleaning',     'LOW',    'MANUAL',           NULL,                                 501,  NULL,      'Deep clean room 501',             NULL,           'floorsupervisor3',  30, 240,  NULL,      NULL,      NULL),
    ('VIP Room Setup',    'HIGH',   'MANUAL',           NULL,                                 410,  NULL,      'Prepare room 410 for a VIP guest',NULL,           'floorsupervisor2',   5,  60,  NULL,      NULL,      NULL)
) AS v(template_name, priority, source, ref, room_no, floor_no, description, mail, username,
       created_ago, allowed, started_ago, completed_ago, remarks)
JOIN task_templates t ON t.name = v.template_name
JOIN users u ON u.username = v.username
LEFT JOIN employees e ON e.email = v.mail || '@optiserve.com'
WHERE NOT EXISTS (SELECT 1 FROM tasks x WHERE x.description = v.description || ' (sample)');

UPDATE service_requests s SET task_id = t.task_id
FROM tasks t
WHERE t.source = 'SERVICE_REQUEST' AND t.source_ref = s.request_code
  AND t.description LIKE '%(sample)' AND s.task_id IS NULL;

UPDATE maintenance_requests m SET task_id = t.task_id
FROM tasks t
WHERE t.source = 'MAINTENANCE' AND t.source_ref = m.request_code
  AND t.description LIKE '%(sample)' AND m.task_id IS NULL;

UPDATE internal_requests r SET delivery_task_id = t.task_id
FROM tasks t
WHERE t.source = 'INTERNAL_REQUEST' AND t.source_ref = r.request_code
  AND t.description LIKE '%(sample)' AND r.delivery_task_id IS NULL;

-- ---------------------------------------------------------------------
-- 10. escalations  (the overdue linen task was moved from Sneha to Priya)
-- ---------------------------------------------------------------------
INSERT INTO escalations (task_id, issue, reason, old_priority, new_priority,
                         from_employee_id, to_employee_id, escalated_by, escalated_at)
SELECT t.task_id, 'DELAY', 'Not started in time', 'MEDIUM', 'HIGH', f.employee_id, n.employee_id, u.user_id, now() - interval '20 minutes'
FROM tasks t
JOIN employees f ON f.email = 'sneha.patel@optiserve.com'
JOIN employees n ON n.email = 'priya.singh@optiserve.com'
JOIN users u ON u.username = 'floorsupervisor2'
WHERE t.description = 'Change the linen of room 301 (sample)'
  AND NOT EXISTS (SELECT 1 FROM escalations x WHERE x.task_id = t.task_id);

UPDATE tasks t SET assigned_employee_id = x.to_employee_id
FROM escalations x
WHERE x.task_id = t.task_id AND t.description LIKE '%(sample)'
  AND t.completed_at IS NULL AND x.to_employee_id IS NOT NULL;

-- ---------------------------------------------------------------------
-- 11. task_history
-- ---------------------------------------------------------------------
INSERT INTO task_history (task_id, action, note, done_by, done_at)
SELECT t.task_id, v.action, v.note, NULL, v.done_at
FROM tasks t
CROSS JOIN LATERAL (VALUES
    ('CREATED',    'Task created',                t.created_at),
    ('ASSIGNED',   'Assigned by the engine',      CASE WHEN t.assigned_employee_id IS NOT NULL THEN t.created_at END),
    ('STARTED',    'Work started',                t.started_at),
    ('COMPLETED',  'Work completed',              t.completed_at),
    ('ESCALATED',  'Escalated: not started in time',
        (SELECT MIN(x.escalated_at) FROM escalations x WHERE x.task_id = t.task_id)),
    ('REASSIGNED', 'Given to another employee',
        (SELECT MIN(x.escalated_at) FROM escalations x WHERE x.task_id = t.task_id AND x.to_employee_id IS NOT NULL))
) AS v(action, note, done_at)
WHERE t.description LIKE '%(sample)' AND v.done_at IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM task_history h WHERE h.task_id = t.task_id AND h.action = v.action);

-- ---------------------------------------------------------------------
-- 12. assignments  and  assignment_scores
-- ---------------------------------------------------------------------
-- First assignment of each assigned task (for the escalated task: the first employee)
INSERT INTO assignments (task_id, employee_id, mode, type, assigned_at)
SELECT t.task_id,
       COALESCE((SELECT x.from_employee_id FROM escalations x WHERE x.task_id = t.task_id LIMIT 1), t.assigned_employee_id),
       'SKILL_PRIORITY', 'AUTO', t.created_at
FROM tasks t
WHERE t.description LIKE '%(sample)' AND t.assigned_employee_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM assignments a WHERE a.task_id = t.task_id);

-- The escalated task was re-assigned by hand (override needs a reason)
INSERT INTO assignments (task_id, employee_id, mode, type, override_reason, assigned_by, assigned_at)
SELECT x.task_id, x.to_employee_id, 'SKILL_PRIORITY', 'OVERRIDE', 'Task was delayed', u.user_id, x.escalated_at
FROM escalations x
JOIN tasks t ON t.task_id = x.task_id AND t.description LIKE '%(sample)'
JOIN users u ON u.username = 'staffmanager'
WHERE x.to_employee_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM assignments a WHERE a.task_id = x.task_id AND a.type = 'OVERRIDE');

INSERT INTO assignment_scores (assignment_id, skill_score, floor_proximity_score, pending_workload_score,
                               shift_buffer_score, room_priority_score)
SELECT a.assignment_id,
       CASE WHEN EXISTS (SELECT 1 FROM employee_skills es JOIN template_skills ts ON ts.skill_id = es.skill_id
                         WHERE es.employee_id = a.employee_id AND ts.template_id = t.template_id
                           AND es.skill_level = 'PRIMARY') THEN 100 ELSE 60 END,
       GREATEST(25, 100 - 25 * ABS(e.home_floor - COALESCE(t.floor_no, r.floor_no))),
       75, 80,
       CASE t.priority WHEN 'LOW' THEN 25 WHEN 'MEDIUM' THEN 50 WHEN 'HIGH' THEN 75 ELSE 100 END
FROM assignments a
JOIN tasks t ON t.task_id = a.task_id AND t.description LIKE '%(sample)'
JOIN employees e ON e.employee_id = a.employee_id
LEFT JOIN rooms r ON r.room_no = t.room_no
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- 13. vendor_orders  (one order at each stage)
-- ---------------------------------------------------------------------
INSERT INTO vendor_orders (item_id, vendor_id, order_type, qty_ordered, qty_received, created_by,
                           created_at, vendor_assigned_at, processing_at, delivered_at)
SELECT i.item_id, vd.vendor_id, v.order_type, v.qty, v.received, u.user_id,
       now() - make_interval(days => v.days_ago),
       CASE WHEN v.stage >= 1 THEN now() - make_interval(days => v.days_ago) END,
       CASE WHEN v.stage >= 2 THEN now() - make_interval(days => v.days_ago) END,
       CASE WHEN v.stage >= 3 THEN now() END
FROM (VALUES
    ('Bed Sheet',    'DEFAULT',   40,  0, 0, 0),
    ('Hand Soap',    'DEFAULT',   50,  0, 1, 1),
    ('Toiletry Kit', 'CUSTOMIZE', 60,  0, 2, 2),
    ('Bath Towel',   'DEFAULT',   80, 80, 6, 3),
    ('Shampoo',      'CUSTOMIZE', 30, 20, 5, 3)
) AS v(item_name, order_type, qty, received, days_ago, stage)
JOIN items i ON i.name = v.item_name
JOIN vendors vd ON vd.sector = i.category
     AND vd.name IN ('LinenCraft Textiles', 'PureNest Toiletries', 'SparkClean Supplies')
CROSS JOIN (SELECT user_id FROM users WHERE username = 'inventorymanager') u
WHERE NOT EXISTS (SELECT 1 FROM vendor_orders o WHERE o.item_id = i.item_id AND o.qty_ordered = v.qty);

-- ---------------------------------------------------------------------
-- 14. notifications
-- ---------------------------------------------------------------------
INSERT INTO notifications (user_id, message, link, read_at)
SELECT u.user_id, v.message, v.link, CASE WHEN v.is_read THEN now() END
FROM (VALUES
    ('inventorymanager', 'Low stock: Hand Soap',                        '/inventory', FALSE),
    ('inventorymanager', 'New floor request: spare sheets for floor 5', '/inventory', FALSE),
    ('controlroom',      'Energy limit crossed in room 208',            '/energy',    FALSE),
    ('floorsupervisor2', 'Linen change of room 301 is overdue',         '/tasks',     FALSE),
    ('floorsupervisor',  'Room 102 is ready for inspection',            '/rooms',     TRUE),
    ('staffmanager',     'A VIP room task is waiting for staff',        '/tasks',     FALSE)
) AS v(username, message, link, is_read)
JOIN users u ON u.username = v.username
WHERE NOT EXISTS (SELECT 1 FROM notifications n WHERE n.user_id = u.user_id AND n.message = v.message);

-- ---------------------------------------------------------------------
-- Check: every table should have rows
-- ---------------------------------------------------------------------
SELECT 'users' AS table_name, COUNT(*) AS rows FROM users
UNION ALL SELECT 'user_floors', COUNT(*) FROM user_floors
UNION ALL SELECT 'shifts', COUNT(*) FROM shifts
UNION ALL SELECT 'skills', COUNT(*) FROM skills
UNION ALL SELECT 'employees', COUNT(*) FROM employees
UNION ALL SELECT 'employee_skills', COUNT(*) FROM employee_skills
UNION ALL SELECT 'attendance', COUNT(*) FROM attendance
UNION ALL SELECT 'task_templates', COUNT(*) FROM task_templates
UNION ALL SELECT 'template_skills', COUNT(*) FROM template_skills
UNION ALL SELECT 'tasks', COUNT(*) FROM tasks
UNION ALL SELECT 'task_history', COUNT(*) FROM task_history
UNION ALL SELECT 'escalations', COUNT(*) FROM escalations
UNION ALL SELECT 'mode_weights', COUNT(*) FROM mode_weights
UNION ALL SELECT 'engine_settings', COUNT(*) FROM engine_settings
UNION ALL SELECT 'assignments', COUNT(*) FROM assignments
UNION ALL SELECT 'assignment_scores', COUNT(*) FROM assignment_scores
UNION ALL SELECT 'rooms', COUNT(*) FROM rooms
UNION ALL SELECT 'guests', COUNT(*) FROM guests
UNION ALL SELECT 'bookings', COUNT(*) FROM bookings
UNION ALL SELECT 'service_requests', COUNT(*) FROM service_requests
UNION ALL SELECT 'inspections', COUNT(*) FROM inspections
UNION ALL SELECT 'vendors', COUNT(*) FROM vendors
UNION ALL SELECT 'items', COUNT(*) FROM items
UNION ALL SELECT 'floor_stock', COUNT(*) FROM floor_stock
UNION ALL SELECT 'internal_requests', COUNT(*) FROM internal_requests
UNION ALL SELECT 'vendor_orders', COUNT(*) FROM vendor_orders
UNION ALL SELECT 'energy_readings', COUNT(*) FROM energy_readings
UNION ALL SELECT 'maintenance_requests', COUNT(*) FROM maintenance_requests
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications;
