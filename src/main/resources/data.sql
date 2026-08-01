-- Predefined hotel rooms (hardcoded reference data)
-- Idempotent: INSERT IGNORE skips rows whose primary key already exists.
INSERT IGNORE INTO room (id, room_number, floor, type, price, status) VALUES
    (1,  '101', 1, 'STANDARD', 120.00, 'AVAILABLE'),
    (2,  '102', 1, 'DELUXE',   220.00, 'AVAILABLE'),
    (3,  '103', 1, 'SUITE',    420.00, 'AVAILABLE'),
    (4,  '201', 2, 'STANDARD', 120.00, 'AVAILABLE'),
    (5,  '202', 2, 'DELUXE',   220.00, 'AVAILABLE'),
    (6,  '203', 2, 'SUITE',    420.00, 'AVAILABLE'),
    (7,  '301', 3, 'STANDARD', 120.00, 'AVAILABLE'),
    (8,  '302', 3, 'DELUXE',   220.00, 'AVAILABLE'),
    (9,  '303', 3, 'SUITE',    420.00, 'AVAILABLE'),
    (10, '401', 4, 'STANDARD', 120.00, 'AVAILABLE'),
    (11, '402', 4, 'DELUXE',   220.00, 'AVAILABLE'),
    (12, '403', 4, 'SUITE',    420.00, 'AVAILABLE'),
    (13, '501', 5, 'STANDARD', 120.00, 'AVAILABLE'),
    (14, '502', 5, 'DELUXE',   220.00, 'AVAILABLE'),
    (15, '503', 5, 'SUITE',    420.00, 'AVAILABLE'),
    (16, '601', 6, 'STANDARD', 120.00, 'AVAILABLE'),
    (17, '602', 6, 'DELUXE',   220.00, 'AVAILABLE'),
    (18, '603', 6, 'SUITE',    420.00, 'AVAILABLE');
