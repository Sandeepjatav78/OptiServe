-- 5 floors x 10 rooms: rooms x01–x05 Standard, x06–x08 Deluxe, x09–x10 Suite
INSERT INTO rooms (room_no, floor_no, room_type)
SELECT f * 100 + k,
       f,
       CASE WHEN k <= 5 THEN 'STANDARD' WHEN k <= 8 THEN 'DELUXE' ELSE 'SUITE' END
FROM generate_series(1, 5) AS f, generate_series(1, 10) AS k;
