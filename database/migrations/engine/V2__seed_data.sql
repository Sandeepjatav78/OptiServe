INSERT INTO mode_weights (mode, skill_pct, floor_proximity_pct, pending_workload_pct, shift_buffer_pct, room_priority_pct) VALUES
    ('SKILL_PRIORITY',      40, 15, 15, 15, 15),
    ('TURNAROUND_PRIORITY', 15, 25, 25, 20, 15);

INSERT INTO engine_settings (settings_id, active_mode, updated_by) VALUES (1, 'SKILL_PRIORITY', 1);
