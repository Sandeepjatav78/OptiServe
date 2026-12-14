-- template_id values are used by service and maintenance requests – keep them fixed
INSERT INTO task_templates (template_id, name, category, duration_min, default_priority, description, is_system, updated_by) VALUES
    (1,  'Room Cleaning',       'HOUSEKEEPING',  30, 'MEDIUM', 'Check-out / cleaning requests',               TRUE,  1),
    (2,  'Deep Cleaning',       'HOUSEKEEPING',  90, 'LOW',    'Periodic deep cleaning',                      FALSE, 1),
    (3,  'Linen Change',        'HOUSEKEEPING',  20, 'MEDIUM', 'Change bed and bath linen',                   FALSE, 1),
    (4,  'Laundry Pickup',      'HOUSEKEEPING',  20, 'LOW',    'Service request: Laundry',                    TRUE,  1),
    (5,  'Amenity Delivery',    'GUEST_SERVICE', 15, 'MEDIUM', 'Service requests: towels, pillows, minibar',  TRUE,  1),
    (6,  'Guest Assistance',    'GUEST_SERVICE', 20, 'MEDIUM', 'Service requests: room service, other',       TRUE,  1),
    (7,  'VIP Room Setup',      'GUEST_SERVICE', 45, 'HIGH',   'Prepare room for a VIP guest',                FALSE, 1),
    (8,  'HVAC Repair',         'MAINTENANCE',   60, 'HIGH',   'AC issues & HVAC maintenance requests',       TRUE,  1),
    (9,  'Plumbing Repair',     'MAINTENANCE',   60, 'HIGH',   'Plumbing requests',                           TRUE,  1),
    (10, 'Electrical Repair',   'MAINTENANCE',   45, 'HIGH',   'TV / electrical / lighting requests',         TRUE,  1),
    (11, 'General Maintenance', 'MAINTENANCE',   45, 'MEDIUM', 'Furniture & other maintenance requests',      TRUE,  1),
    (12, 'Stock Delivery',      'INVENTORY',     20, 'MEDIUM', 'Inventory request deliveries',                TRUE,  1),
    (13, 'Minibar Restock',     'INVENTORY',     15, 'LOW',    'Restock room minibar',                        FALSE, 1);

-- skill_id: 1 Cleaning, 2 Laundry, 3 Room Setup, 4 Guest Service, 5 Electrical, 6 HVAC, 7 Plumbing, 8 Maintenance
INSERT INTO template_skills (template_id, skill_id) VALUES
    (1, 1), (2, 1), (3, 2), (3, 1), (4, 2), (5, 3), (5, 4), (6, 4), (7, 3),
    (8, 6), (9, 7), (10, 5), (11, 8), (12, 3), (12, 4), (13, 3);

SELECT setval(pg_get_serial_sequence('task_templates', 'template_id'), (SELECT MAX(template_id) FROM task_templates));
