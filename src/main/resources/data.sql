-- =====================================================================
--  Test data (PostgreSQL / H2 in PostgreSQL mode).
--  Every block only inserts while its table is still empty, so the script
--  runs on every start without duplicating rows or wasting ids.
--    Their dates are relative to today, so there are always active,
--    overdue, returned and lost loans to show.
--  No explicit ids are inserted, so the identity columns stay in sync.
-- =====================================================================

INSERT INTO students (document_number, full_name, grade, email, active)
SELECT * FROM (VALUES
 ('1052400111', 'Valentina Rojas Pérez',     '6A',  CAST('valentina.rojas@colegio.edu.co' AS VARCHAR(120)), TRUE),
 ('1052400222', 'Santiago Gómez Ruiz',       '6A',  NULL,                             TRUE),
 ('1052400333', 'Mariana López Castro',      '7B',  'mariana.lopez@colegio.edu.co',   TRUE),
 ('1052400444', 'Juan David Martínez Soto',  '8A',  NULL,                             TRUE),
 ('1052400555', 'Isabella Torres Vargas',    '9C',  'isabella.torres@colegio.edu.co', TRUE),
 ('1052400666', 'Samuel Hernández Díaz',     '10A', NULL,                             TRUE),
 ('1052400777', 'Sofía Ramírez Moreno',      '10B', 'sofia.ramirez@colegio.edu.co',   TRUE),
 ('1052400888', 'Mateo Castillo Rincón',     '11A', NULL,                             TRUE),
 ('1052400999', 'Luciana Suárez Becerra',    '11A', 'luciana.suarez@colegio.edu.co',  TRUE),
 ('1052401000', 'Tomás Pinzón Ávila',        '5B',  NULL,                             FALSE)
) AS v (document_number, full_name, grade, email, active)
WHERE NOT EXISTS (SELECT 1 FROM students);

INSERT INTO equipment (code, name, category, total_quantity, available_quantity)
SELECT * FROM (VALUES
 ('BAL-001', 'Balón de fútbol N.º 5',        'BALL',       10, 8),
 ('BAL-002', 'Balón de baloncesto N.º 7',    'BALL',        8, 8),
 ('BAL-003', 'Balón de voleibol',            'BALL',        7, 7),
 ('RAQ-001', 'Raqueta de tenis de mesa',     'RACKET',     12, 10),
 ('MAL-001', 'Malla de voleibol',            'NET',         2, 2),
 ('CON-001', 'Juego de conos (x10)',         'TRAINING',    6, 6),
 ('LAZ-001', 'Lazo para saltar',             'TRAINING',   20, 17),
 ('PRO-001', 'Canilleras talla M (par)',     'PROTECTION', 10, 10),
 ('BAL-004', 'Balón de microfútbol',         'BALL',        4, 0)
) AS v (code, name, category, total_quantity, available_quantity)
WHERE NOT EXISTS (SELECT 1 FROM equipment);

-- (document, equipment code, units, loan date offset, due offset, return offset, status, lent by, notes)
INSERT INTO loans (student_id, equipment_id, quantity, loan_date, due_date, return_date, status, lent_by, notes)
SELECT s.id, e.id, v.qty,
       CURRENT_DATE + v.loan_off,
       CURRENT_DATE + v.due_off,
       CASE WHEN v.ret_off IS NULL THEN NULL ELSE CURRENT_DATE + v.ret_off END,
       v.status, v.lent_by, v.notes
FROM (VALUES
    ('1052400111', 'BAL-001', 2,  -2,   1, CAST(NULL AS INT), 'ACTIVE',   'docente', 'Entrenamiento del equipo de fútbol femenino'),
    ('1052400222', 'RAQ-001', 2,  -6,  -1, CAST(NULL AS INT), 'ACTIVE',   'docente', CAST(NULL AS VARCHAR(255))),
    ('1052400333', 'BAL-002', 1, -10,  -7, -8,                'RETURNED', 'docente', NULL),
    ('1052400444', 'LAZ-001', 3,  -1,   3, NULL,              'ACTIVE',   'admin',   'Clase de 8A'),
    ('1052400555', 'BAL-003', 1, -20, -15, -15,               'LOST',     'docente', 'Se pinchó en la cancha del barrio'),
    ('1052400666', 'BAL-004', 4,   0,   2, NULL,              'ACTIVE',   'docente', 'Torneo intercursos de microfútbol'),
    ('1052400111', 'CON-001', 1, -12,  -9, -9,                'RETURNED', 'admin',   NULL)
) AS v (doc, code, qty, loan_off, due_off, ret_off, status, lent_by, notes)
JOIN students s ON s.document_number = v.doc
JOIN equipment e ON e.code = v.code
WHERE NOT EXISTS (SELECT 1 FROM loans);
