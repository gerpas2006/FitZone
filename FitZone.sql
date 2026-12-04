BEGIN;

TRUNCATE TABLE reserva, acceso, cuota, actividad, monitor, usuario, socio, plan CASCADE;

-- Planes
INSERT INTO plan (id, nombre, precio_mensual, incluye_clases, tipo_plan) VALUES
  ('a0000000-0000-0000-0000-000000000001', 'Plan Básico Mensual',      29.99, false, 'BASICO'),
  ('a0000000-0000-0000-0000-000000000002', 'Plan Premium Mensual',     49.99, true,  'PREMIUM'),
  ('a0000000-0000-0000-0000-000000000003', 'Plan Básico Joven',        24.99, false, 'BASICO'),
  ('a0000000-0000-0000-0000-000000000004', 'Plan Premium Joven',       39.99, true,  'PREMIUM'),
  ('a0000000-0000-0000-0000-000000000005', 'Plan Básico Senior',       19.99, false, 'BASICO'),
  ('a0000000-0000-0000-0000-000000000006', 'Plan Premium Senior',      34.99, true,  'PREMIUM'),
  ('a0000000-0000-0000-0000-000000000007', 'Plan Básico Trimestral',   26.99, false, 'BASICO'),
  ('a0000000-0000-0000-0000-000000000008', 'Plan Premium Trimestral',  44.99, true,  'PREMIUM'),
  ('a0000000-0000-0000-0000-000000000009', 'Plan Básico Anual',        23.99, false, 'BASICO'),
  ('a0000000-0000-0000-0000-000000000010', 'Plan Premium Anual',       39.99, true,  'PREMIUM');

-- Socios (tabla auxiliar)
-- tipo: al_dia | pendiente (este mes sin pagar) | pend2 (este y el anterior)
--       | inactivo (los dos anteriores sin pagar, sin cuota de este mes)
CREATE TEMP TABLE seed_socio (
  n int PRIMARY KEY, nombre text, apellidos text, username text,
  dni text, email text, telefono text, dias_alta int, matricula text, plan_n int, tipo text
) ON COMMIT DROP;

INSERT INTO seed_socio VALUES
  ( 1, 'Juan',     'Pérez García',    'jperez',     '12345678Z', 'juan.perez.garcia@gmail.com',  '612345678', 400, '1234BCD',  2, 'al_dia'),
  ( 2, 'María',    'López Rodríguez', 'mlopez',     '23456789D', 'maria.lopez.rod@hotmail.com',  '623456789', 380, NULL,       1, 'al_dia'),
  ( 3, 'Pedro',    'Gómez Sánchez',   'pgomez',     '34567890V', 'pedro.gomez.s@gmail.com',      '634567890', 350, '5678DFG',  8, 'pendiente'),
  ( 4, 'Ana',      'Martín Alonso',   'amartin',    '45678901G', 'ana.martin.alonso@outlook.es', '645678901', 330, NULL,       3, 'inactivo'),
  ( 5, 'Luis',     'Hernández Gil',   'lhernandez', '56789012B', 'luis.hernandez.gil@gmail.com', '656789012', 300, '9012GHJ',  4, 'al_dia'),
  ( 6, 'Carmen',   'Navarro Cano',    'cnavarro',   '67890123B', 'carmen.navarro.c@gmail.com',   '667890123', 280, NULL,       2, 'al_dia'),
  ( 7, 'Sergio',   'Romero Torres',   'sromero',    '78901234X', 'sergio.romero.t@yahoo.es',     '678901234', 260, '3456KLM',  8, 'al_dia'),
  ( 8, 'Paula',    'Serrano Marín',   'pserrano',   '89012345E', 'paula.serrano.m@gmail.com',    '689012345', 240, NULL,       1, 'inactivo'),
  ( 9, 'Diego',    'Blanco Morales',  'dblanco',    '90123456A', 'diego.blanco.m@gmail.com',     '690123456', 220, NULL,       2, 'pend2'),
  (10, 'Isabel',   'Suárez Ortega',   'isuarez',    '10234567G', 'isabel.suarez.o@hotmail.com',  '601234567', 200, NULL,       6, 'al_dia'),
  (11, 'Natalia',  'Castro Iglesias', 'ncastro',    '11223344B', 'natalia.castro.i@gmail.com',   '611223344', 380, '7890NPR', 10, 'al_dia'),
  (12, 'Alberto',  'Vega Molina',     'avega',      '21436587N', 'alberto.vega.m@gmail.com',     '621436587', 180, '2345RST',  9, 'al_dia'),
  (13, 'Lucía',    'Fernández Ruiz',  'lfernandez', '32547698F', 'lucia.fernandez.r@gmail.com',  '632547698', 160, NULL,       4, 'al_dia'),
  (14, 'Javier',   'Moreno Díaz',     'jmoreno',    '43658709V', 'javier.moreno.d@outlook.es',   '643658709', 150, NULL,       1, 'pendiente'),
  (15, 'Elena',    'Jiménez Muñoz',   'ejimenez',   '54769810W', 'elena.jimenez.m@gmail.com',    '654769810', 140, NULL,       2, 'al_dia'),
  (16, 'Raúl',     'Álvarez Romero',  'ralvarez',   '65870921W', 'raul.alvarez.r@gmail.com',     '665870921', 120, '6789STV', 10, 'al_dia'),
  (17, 'Marta',    'Ruiz Delgado',    'mruiz',      '76981032D', 'marta.ruiz.d@hotmail.com',     '676981032', 100, NULL,       5, 'al_dia'),
  (18, 'Pablo',    'Ortiz Herrera',   'portiz',     '87092143K', 'pablo.ortiz.h@gmail.com',      '687092143',  90, NULL,       8, 'al_dia'),
  (19, 'Sofía',    'Ramos Vázquez',   'sramos',     '98103254C', 'sofia.ramos.v@gmail.com',      '698103254',  70, NULL,       3, 'pendiente'),
  (20, 'Andrés',   'Castillo Peña',   'acastillo',  '19283746V', 'andres.castillo.p@yahoo.es',   '619283746',  60, '0123VWX',  2, 'al_dia'),
  (21, 'Cristina', 'Molina Gil',      'cmolina',    '28374651B', 'cristina.molina.g@gmail.com',  '628374651',  45, NULL,       7, 'al_dia'),
  (22, 'Hugo',     'Prieto Santos',   'hprieto',    '37465829W', 'hugo.prieto.s@gmail.com',      '637465829',  30, NULL,       4, 'al_dia'),
  (23, 'Irene',    'Gallego Vidal',   'igallego',   '46572938P', 'irene.gallego.v@outlook.es',   '646572938',  12, NULL,       2, 'al_dia'),
  (24, 'Daniel',   'Rubio León',      'drubio',     '51627384C', 'daniel.rubio.l@gmail.com',     '651627384',   3, NULL,       1, 'al_dia');

INSERT INTO socio (id, dni, email, telefono, fecha_alta, matricula, estado, plan_id)
SELECT ('b0000000-0000-0000-0000-' || lpad(n::text, 12, '0'))::uuid,
       dni, email, telefono, current_date - dias_alta, matricula,
       CASE WHEN tipo = 'inactivo' THEN 'INACTIVO' ELSE 'ACTIVO' END,
       ('a0000000-0000-0000-0000-' || lpad(plan_n::text, 12, '0'))::uuid
FROM seed_socio;

-- Usuarios (contraseña: FitZone2026)
INSERT INTO usuario (id, nombre, apellidos, username, password, rol, socio_id) VALUES
  ('c0000000-0000-0000-0000-000000000001', 'Administrador', 'General',     'admin',      '{bcrypt}$2a$10$aWZ8MPyvvDVogW4AvycnNefN1bdrq116Dy58dZz8fiDiSqRqp4fay', 'ADMIN',     NULL),
  ('c0000000-0000-0000-0000-000000000002', 'Laura',         'Sanz Prieto', 'recepcion',  '{bcrypt}$2a$10$aWZ8MPyvvDVogW4AvycnNefN1bdrq116Dy58dZz8fiDiSqRqp4fay', 'RECEPCION', NULL),
  ('c0000000-0000-0000-0000-000000000003', 'Miguel',        'Torres Lara', 'recepcion2', '{bcrypt}$2a$10$aWZ8MPyvvDVogW4AvycnNefN1bdrq116Dy58dZz8fiDiSqRqp4fay', 'RECEPCION', NULL);

INSERT INTO usuario (id, nombre, apellidos, username, password, rol, socio_id)
SELECT ('c0000000-0000-0000-0001-' || lpad(n::text, 12, '0'))::uuid,
       nombre, apellidos, username,
       '{bcrypt}$2a$10$aWZ8MPyvvDVogW4AvycnNefN1bdrq116Dy58dZz8fiDiSqRqp4fay',
       'SOCIO', ('b0000000-0000-0000-0000-' || lpad(n::text, 12, '0'))::uuid
FROM seed_socio;

-- Cuotas: una por socio y mes desde su alta (máx. 14 meses) hasta el mes actual
INSERT INTO cuota (id, mes, anio, importe, estado, fecha_pago, socio_id, plan_id)
SELECT gen_random_uuid(),
       extract(month FROM m.mes)::int, extract(year FROM m.mes)::int,
       p.precio_mensual, e.estado,
       CASE WHEN e.estado = 'PAGADA'
            THEN least(m.mes + ((s.n + extract(month FROM m.mes)::int) % 5) * interval '1 day'
                             + interval '10 hours' + (s.n * 7) * interval '1 minute',
                       now() - interval '5 minutes')
       END,
       ('b0000000-0000-0000-0000-' || lpad(s.n::text, 12, '0'))::uuid, p.id
FROM seed_socio s
JOIN plan p ON p.id = ('a0000000-0000-0000-0000-' || lpad(s.plan_n::text, 12, '0'))::uuid
CROSS JOIN LATERAL generate_series(
       greatest(date_trunc('month', current_date - s.dias_alta),
                date_trunc('month', current_date) - interval '13 months'),
       date_trunc('month', current_date) - CASE WHEN s.tipo = 'inactivo' THEN interval '1 month' ELSE interval '0' END,
       interval '1 month') AS m(mes)
CROSS JOIN LATERAL (
  SELECT CASE
    WHEN s.tipo = 'pendiente' AND m.mes = date_trunc('month', current_date) THEN 'PENDIENTE'
    WHEN s.tipo = 'pend2'     AND m.mes >= date_trunc('month', current_date) - interval '1 month' THEN 'PENDIENTE'
    WHEN s.tipo = 'inactivo'  AND m.mes >= date_trunc('month', current_date) - interval '2 months' THEN 'PENDIENTE'
    ELSE 'PAGADA'
  END AS estado
) e;

-- Monitores
INSERT INTO monitor (id, nombre, apellido) VALUES
  ('d0000000-0000-0000-0000-000000000001', 'Carlos', 'Méndez'),
  ('d0000000-0000-0000-0000-000000000002', 'Laura',  'Ibáñez'),
  ('d0000000-0000-0000-0000-000000000003', 'Sergio', 'Paredes'),
  ('d0000000-0000-0000-0000-000000000004', 'Nuria',  'Campos'),
  ('d0000000-0000-0000-0000-000000000005', 'Óscar',  'Fuentes');

-- Actividades: 8 pasadas, 2 hoy (HIIT llena) y 14 próximas
INSERT INTO actividad (id, nombre, fecha_hora, duracion_minutos, sala, aforo_maximo, monitor_id)
SELECT ('e0000000-0000-0000-0000-' || lpad(v.n::text, 12, '0'))::uuid, v.nombre,
       CASE WHEN v.hoy_en_horas IS NOT NULL
            THEN date_trunc('hour', now()) + v.hoy_en_horas * interval '1 hour'
            ELSE current_date + v.dias * interval '1 day' + v.hora END,
       v.duracion, v.sala, v.aforo,
       ('d0000000-0000-0000-0000-' || lpad(v.monitor::text, 12, '0'))::uuid
FROM (VALUES
  ( 1, 'Spinning Mañana',       -9, time '09:00', NULL, 45, 'Sala 1', 20, 1),
  ( 2, 'Yoga Suave',            -8, time '19:00', NULL, 60, 'Sala 2', 15, 2),
  ( 3, 'Body Pump',             -7, time '18:00', NULL, 50, 'Sala 1', 20, 3),
  ( 4, 'Pilates Core',          -5, time '10:00', NULL, 55, 'Sala 3', 12, 4),
  ( 5, 'CrossTraining Express', -4, time '20:00', NULL, 30, 'Sala 1', 16, 5),
  ( 6, 'Zumba Fiesta',          -3, time '19:30', NULL, 60, 'Sala 2', 25, 2),
  ( 7, 'Spinning Tarde',        -2, time '18:30', NULL, 45, 'Sala 1', 20, 1),
  ( 8, 'Yoga Atardecer',        -1, time '20:00', NULL, 60, 'Sala 2', 15, 2),
  ( 9, 'HIIT Mediodía',          0, NULL,          2,   30, 'Sala 1',  3, 5),
  (10, 'Stretching Relax',       0, NULL,          4,   40, 'Sala 3', 12, 4),
  (11, 'Spinning Intenso',       1, time '09:00', NULL, 45, 'Sala 1', 20, 1),
  (12, 'Pilates Reformer',       1, time '18:00', NULL, 55, 'Sala 3', 10, 4),
  (13, 'Body Combat',            2, time '19:00', NULL, 55, 'Sala 1', 20, 3),
  (14, 'Yoga Flow',              2, time '20:00', NULL, 60, 'Sala 2', 15, 2),
  (15, 'CrossTraining Pro',      3, time '18:30', NULL, 45, 'Sala 1', 16, 5),
  (16, 'Zumba Latino',           4, time '19:30', NULL, 60, 'Sala 2', 25, 2),
  (17, 'GAP Glúteos',            5, time '10:00', NULL, 45, 'Sala 3', 15, 4),
  (18, 'Spinning Domingo',       6, time '11:00', NULL, 50, 'Sala 1', 20, 1),
  (19, 'Boxeo Técnico',          7, time '19:00', NULL, 60, 'Sala 1', 14, 3),
  (20, 'Funcional Senior',       8, time '11:00', NULL, 45, 'Sala 3', 12, 4),
  (21, 'Body Pump Plus',         9, time '18:00', NULL, 50, 'Sala 1', 20, 3),
  (22, 'Yoga Restaurativo',     10, time '20:00', NULL, 60, 'Sala 2', 15, 2),
  (23, 'Ciclo Indoor Noche',    12, time '21:00', NULL, 45, 'Sala 1', 20, 1),
  (24, 'Pilates Mat',           13, time '10:00', NULL, 55, 'Sala 3', 12, 4)
) AS v(n, nombre, dias, hora, hoy_en_horas, duracion, sala, aforo, monitor);

-- Reservas: solo Premium al día, máximo 3 futuras por socio
INSERT INTO reserva (id, fecha_reserva, socio_id, actividad_id)
SELECT gen_random_uuid(), least(a.fecha_hora - interval '2 days', now() - interval '1 hour'), u.socio_id, a.id
FROM (VALUES
  ('jperez', 1), ('jperez', 3), ('jperez', 8), ('jperez', 11), ('jperez', 14),
  ('lhernandez', 2), ('lhernandez', 12), ('lhernandez', 15),
  ('cnavarro', 4), ('cnavarro', 9), ('cnavarro', 13),
  ('sromero', 5), ('sromero', 7), ('sromero', 9), ('sromero', 11), ('sromero', 16),
  ('isuarez', 2), ('isuarez', 6), ('isuarez', 20),
  ('ncastro', 1), ('ncastro', 8), ('ncastro', 9), ('ncastro', 14),
  ('lfernandez', 6), ('lfernandez', 16), ('lfernandez', 17),
  ('ejimenez', 3), ('ejimenez', 11), ('ejimenez', 13), ('ejimenez', 19),
  ('ralvarez', 7), ('ralvarez', 15),
  ('portiz', 5), ('portiz', 21),
  ('acastillo', 18), ('acastillo', 22),
  ('hprieto', 17),
  ('igallego', 24)
) AS r(username, act)
JOIN usuario u   ON u.username = r.username
JOIN actividad a ON a.id = ('e0000000-0000-0000-0000-' || lpad(r.act::text, 12, '0'))::uuid;

-- Accesos: historial de 13 días (socios al día, con salida)
INSERT INTO acceso (id, fecha_hora_entrada, fecha_hora_salida, resultado, motivo_rechazo, bonificacion_parking_aplicada, socio_id)
SELECT gen_random_uuid(), ent.entrada,
       ent.entrada + (45 + (s.n * 13 + d * 7) % 60) * interval '1 minute',
       true, NULL, s.matricula IS NOT NULL AND (s.n + d) % 2 = 0,
       ('b0000000-0000-0000-0000-' || lpad(s.n::text, 12, '0'))::uuid
FROM seed_socio s
CROSS JOIN generate_series(1, 13) AS d
CROSS JOIN LATERAL (
  SELECT current_date - d + interval '7 hours' + ((s.n * 37 + d * 11) % 780) * interval '1 minute' AS entrada
) ent
WHERE s.tipo = 'al_dia' AND (s.n + d) % 3 = 0 AND ent.entrada >= (current_date - s.dias_alta);

-- Accesos de hoy: 6 dentro, 4 que ya salieron y 3 rechazados
INSERT INTO acceso (id, fecha_hora_entrada, fecha_hora_salida, resultado, motivo_rechazo, bonificacion_parking_aplicada, socio_id)
SELECT gen_random_uuid(), now() - v.hace_min * interval '1 minute',
       CASE WHEN v.estuvo_min IS NULL THEN NULL
            ELSE now() - (v.hace_min - v.estuvo_min) * interval '1 minute' END,
       v.resultado, v.motivo, v.parking, u.socio_id
FROM (VALUES
  ('lhernandez',  25, NULL, true,  NULL,              true),
  ('cnavarro',    40, NULL, true,  NULL,              false),
  ('isuarez',     55, NULL, true,  NULL,              false),
  ('ralvarez',    70, NULL, true,  NULL,              true),
  ('mruiz',       85, NULL, true,  NULL,              false),
  ('portiz',     100, NULL, true,  NULL,              false),
  ('mlopez',     180,   60, true,  NULL,              false),
  ('ejimenez',   200,   75, true,  NULL,              false),
  ('avega',      150,   50, true,  NULL,              true),
  ('acastillo',  130,   45, true,  NULL,              true),
  ('pgomez',      50, NULL, false, 'CUOTA_PENDIENTE', false),
  ('jmoreno',     95, NULL, false, 'CUOTA_PENDIENTE', false),
  ('amartin',    120, NULL, false, 'INACTIVO',        false)
) AS v(username, hace_min, estuvo_min, resultado, motivo, parking)
JOIN usuario u ON u.username = v.username;

-- Rechazos de días anteriores
INSERT INTO acceso (id, fecha_hora_entrada, fecha_hora_salida, resultado, motivo_rechazo, bonificacion_parking_aplicada, socio_id)
SELECT gen_random_uuid(), current_date - v.dias + v.hora, NULL, false, v.motivo, false, u.socio_id
FROM (VALUES
  ('pserrano', 2, time '18:10', 'INACTIVO'),
  ('dblanco',  1, time '08:45', 'CUOTA_PENDIENTE'),
  ('sramos',   1, time '19:20', 'CUOTA_PENDIENTE')
) AS v(username, dias, hora, motivo)
JOIN usuario u ON u.username = v.username;

COMMIT;