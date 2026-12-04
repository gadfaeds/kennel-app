-- =====================================================================
-- 02_insert.sql  |  Datos de muestra (ejecutar DESPUÉS del 01)
-- Los IDs IDENTITY empiezan en 1 en una base recién creada, por eso
-- se pueden referenciar por número. Si re-ejecutas, corre antes el 01.
-- =====================================================================

-- Catálogos
INSERT INTO breeds (breed_code, breed_name) VALUES
('LAB','Labrador Retriever'), ('GSD','German Shepherd'), ('BUL','Bulldog'),
('POO','Poodle'), ('BEA','Beagle'), ('CHI','Chihuahua'),
('GOL','Golden Retriever'), ('HUS','Siberian Husky'), ('MIX','Mixed Breed');

INSERT INTO sizes (size_code, size_description) VALUES
('SM','Small'), ('MD','Medium'), ('LG','Large');

INSERT INTO types_of_people (people_type_code, people_type_description) VALUES
('OWN','Owner'), ('EMP','Employee'), ('VET','Vet');

INSERT INTO treatment_types (treatment_type_code, treatment_type_description) VALUES
('EXAM','Exam'), ('VAC','Vaccinations'), ('DEW','Deworming'),
('STER','Sterilization'), ('DENT','Dental Cleaning'), ('WALK','Take for a Walk');

INSERT INTO roles (role_name, role_description) VALUES
('Administrator','Gestiona usuarios, catálogos y toda la información'),
('Employee','Registra perros, estancias y pagos'),
('Vet','Registra tratamientos veterinarios'),
('Client','Consulta sus perros y solicita adopciones');

INSERT INTO kennels (capacity, daily_charge, other_details) VALUES
(2, 150.00, 'Interior, zona A'),
(2, 150.00, 'Interior, zona A'),
(1, 220.00, 'Suite individual con aire acondicionado'),
(3, 120.00, 'Exterior con sombra'),
(1, 220.00, 'Suite individual'),
(4, 100.00, 'Área de refugio');

-- People (1-2 y 11: empleados | 3-4: veterinarios | resto: dueños/solicitantes)
INSERT INTO people (people_type_code, first_name, last_name, street, city, state, zip_code, email_address, home_phone, cell_number) VALUES
('EMP','Carlos','Ramírez','Blvd. Kino 120','Hermosillo','Sonora','83000','carlos.ramirez@perrera.mx','662-210-1001','662-111-0001'),
('EMP','Lucía','Fernández','Calle Reforma 45','Hermosillo','Sonora','83010','lucia.fernandez@perrera.mx','662-210-1002','662-111-0002'),
('VET','Mariana','Torres','Av. Rosales 300','Hermosillo','Sonora','83050','mariana.torres@vetsonora.mx','662-210-1003','662-111-0003'),
('VET','Jorge','Salazar','Calle Sonora 78','Hermosillo','Sonora','83060','jorge.salazar@vetsonora.mx','662-210-1004','662-111-0004'),
('OWN','Ana','López','Calle Yucatán 12','Hermosillo','Sonora','83100','ana.lopez@mail.com','662-210-2001','662-222-0001'),
('OWN','Luis','Pérez','Av. Universidad 410','Hermosillo','Sonora','83120','luis.perez@mail.com',NULL,'662-222-0002'),
('OWN','María','Soto','Calle Nayarit 55','Hermosillo','Sonora','83130','maria.soto@mail.com','662-210-2003','662-222-0003'),
('OWN','Roberto','Gámez','Calle Michoacán 9','Hermosillo','Sonora','83140','roberto.gamez@mail.com',NULL,'662-222-0004'),
('OWN','Elena','Valenzuela','Blvd. Colosio 800','Hermosillo','Sonora','83150','elena.valenzuela@mail.com','662-210-2005','662-222-0005'),
('OWN','Pedro','Acosta','Calle Veracruz 33','Hermosillo','Sonora','83160','pedro.acosta@mail.com',NULL,'662-222-0006'),
('EMP','Sofía','Montaño','Calle Allende 90','Hermosillo','Sonora','83020','sofia.montano@perrera.mx','662-210-1011','662-111-0011'),
('OWN','Diego','Rivera','Calle Sinaloa 21','Hermosillo','Sonora','83170','diego.rivera@mail.com',NULL,'662-222-0007');

-- Dogs
INSERT INTO dogs (breed_code, person_id, size_code, abandoned_yn, name, exhibitions, titles, age, date_of_birth, gender, weight, date_arrived, date_adopted, date_departed, selling_price) VALUES
('LAB',  5,'LG','N','Max',   'Expo Canina Hermosillo 2025','Mejor de raza 2025', 4,'2022-05-10','Male',  30.50,'2026-10-20',NULL,NULL,NULL),
('GOL',  6,'LG','N','Luna',  NULL,NULL,                                          3,'2023-03-14','Female',27.80,'2026-11-02',NULL,NULL,NULL),
('GSD',NULL,'LG','Y','Rocky', NULL,NULL,                                          5,'2021-08-01','Male',  34.20,'2026-08-15',NULL,NULL,500.00),
('POO',  7,'SM','N','Bella', 'Concurso Nacional Poodle 2025','Segundo lugar',     2,'2024-06-21','Female', 6.40,'2026-11-10',NULL,NULL,NULL),
('BEA', 12,'MD','Y','Toby',  NULL,NULL,                                          3,'2023-09-09','Male',  11.30,'2026-07-01','2026-09-15',NULL,400.00),
('CHI',  8,'SM','N','Coco',  NULL,NULL,                                          6,'2020-12-12','Female', 2.90,'2026-11-15',NULL,NULL,NULL),
('HUS',  9,'LG','N','Zeus',  NULL,NULL,                                          4,'2022-01-30','Male',  25.00,'2026-09-01',NULL,'2026-09-10',NULL),
('MIX',NULL,'MD','Y','Nala',  NULL,NULL,                                          2,'2024-02-02','Female',14.70,'2026-09-20',NULL,NULL,300.00),
('BUL', 10,'MD','N','Thor',  NULL,NULL,                                          5,'2021-04-18','Male',  22.10,'2026-11-20',NULL,NULL,NULL),
('LAB',NULL,'MD','Y','Mia',   NULL,NULL,                                          1,'2025-10-05','Female',18.00,'2026-10-05',NULL,NULL,350.00),
('GSD',  6,'LG','N','Rex',   'Expo Canina Sonora 2023','Campeón regional',        7,'2019-07-07','Male',  36.80,'2026-10-01',NULL,'2026-10-08',NULL),
('GOL',NULL,'MD','Y','Daisy', NULL,NULL,                                          1,'2025-12-01','Female',17.20,'2026-10-12',NULL,NULL,350.00);

-- Dogs_in_Kennels
INSERT INTO dogs_in_kennels (dog_id, kennel_id, date_from, date_to, amount_due, comments) VALUES
(1, 1,'2026-10-20','2026-10-27',1050.00,'Estancia por viaje de la familia'),
(2, 1,'2026-11-02','2026-11-09',1050.00,'Estancia por vacaciones'),
(1, 2,'2026-11-12','2026-11-14', 300.00,'Segunda estancia corta'),
(3, 6,'2026-08-15',NULL,          0.00,'Perro de refugio, sin cargo'),
(4, 4,'2026-11-10','2026-11-17', 840.00,NULL),
(5, 6,'2026-07-01','2026-09-15',   0.00,'Refugio; adoptado'),
(6, 4,'2026-11-15','2026-11-22', 840.00,NULL),
(7, 2,'2026-09-01','2026-09-10',1350.00,NULL),
(8, 6,'2026-09-20',NULL,          0.00,'Perro de refugio, sin cargo'),
(9, 5,'2026-11-20','2026-11-30',2200.00,'Suite individual'),
(10,6,'2026-10-05',NULL,          0.00,'Perro de refugio, sin cargo'),
(11,3,'2026-10-01','2026-10-08',1540.00,NULL),
(12,6,'2026-10-12',NULL,          0.00,'Perro de refugio, sin cargo');

-- Treatments
INSERT INTO treatments (dog_id, person_id, treatment_type_code, date_of_treatment, cost_of_treatment, other_details) VALUES
(1, 3,'VAC', '2026-10-21', 350.00,'Vacuna anual'),
(2, 3,'EXAM','2026-11-03', 400.00,NULL),
(3, 4,'EXAM','2026-08-16', 400.00,'Revisión de ingreso'),
(3, 4,'VAC', '2026-08-20', 350.00,NULL),
(3, 4,'STER','2026-09-05',1800.00,'Sin complicaciones'),
(5, 3,'DEW', '2026-07-03', 150.00,NULL),
(8, 4,'EXAM','2026-09-21', 400.00,NULL),
(10,3,'VAC', '2026-10-06', 350.00,NULL),
(12,3,'DEW', '2026-10-13', 150.00,NULL),
(6, 4,'DENT','2026-11-16', 900.00,NULL),
(9, 3,'EXAM','2026-11-21', 400.00,NULL),
(1, 1,'WALK','2026-10-22',   0.00,'Paseo de 30 minutos'),
(8, 2,'WALK','2026-09-22',   0.00,'Paseo de 30 minutos');

-- Users (los hashes son de ejemplo, no contraseñas reales)
INSERT INTO users (person_id, role_id, username, password_hash, is_active) VALUES
(11,1,'smontano','$2b$12$K1x9Qw3eRtYuIoPaSdFgHuJkLzXcVbNmQwErTyUiOpAsDfGhJkLzX',TRUE),
(1, 2,'cramirez','$2b$12$P0o9I8u7Y6t5R4e3W2q1AaSsDdFfGgHhJjKkLlZzXxCcVvBbNnMmQ',TRUE),
(2, 2,'lfernandez','$2b$12$M1n2B3v4C5x6Z7a8S9d0FfGgHhJjKkLlQqWwEeRrTtYyUuIiOoPp',TRUE),
(3, 3,'mtorres','$2b$12$Z9x8C7v6B5n4M3a2S1d0FfGgHhJjKkLlPpOoIiUuYyTtRrEeWwQq',TRUE),
(4, 3,'jsalazar','$2b$12$A1s2D3f4G5h6J7k8L9z0XxCcVvBbNnMmQqWwEeRrTtYyUuIiOoPp',FALSE),
(5, 4,'alopez','$2b$12$Q1w2E3r4T5y6U7i8O9p0AaSsDdFfGgHhJjKkLlZzXxCcVvBbNnMm',TRUE),
(12,4,'drivera','$2b$12$L0k9J8h7G6f5D4s3A2q1WwEeRrTtYyUuIiOoPpZzXxCcVvBbNnMm',TRUE);

-- Adoption_Requests
INSERT INTO adoption_requests (dog_id, person_id, request_date, request_status, reviewed_by, review_date, comments) VALUES
(3, 12,'2026-11-05','Pending',  NULL,NULL,        'Interesado, cuenta con patio'),
(8,  7,'2026-11-08','Approved', 1,   '2026-11-12','Visita domiciliaria aprobada; pendiente de entrega'),
(8,  8,'2026-11-09','Rejected', 2,   '2026-11-13','Vive en un espacio muy reducido'),
(10, 5,'2026-11-18','Pending',  NULL,NULL,        NULL),
(12, 6,'2026-11-01','Cancelled',1,   '2026-11-04','El solicitante desistió'),
(5, 12,'2026-08-20','Approved', 1,   '2026-09-15','Adopción completada');

-- Payments (varios abonos por estancia en algunos casos)
INSERT INTO payments (dog_id, kennel_id, date_from, payment_date, payment_amount, payment_method, reference, comments) VALUES
(1, 1,'2026-10-20','2026-10-20', 500.00,'Cash',    NULL,        'Anticipo'),
(1, 1,'2026-10-20','2026-10-27', 550.00,'Card',    'VISA-4417', 'Liquidación'),
(2, 1,'2026-11-02','2026-11-02', 600.00,'Transfer','TRF-883421','Anticipo'),
(2, 1,'2026-11-02','2026-11-09', 200.00,'Cash',    NULL,        'Abono parcial'),
(1, 2,'2026-11-12','2026-11-14', 300.00,'Cash',    NULL,        NULL),
(4, 4,'2026-11-10','2026-11-17', 840.00,'Card',    'MC-2290',   NULL),
(6, 4,'2026-11-15','2026-11-15', 300.00,'Cash',    NULL,        'Anticipo'),
(7, 2,'2026-09-01','2026-09-10',1350.00,'Card',    'VISA-1138', NULL),
(9, 5,'2026-11-20','2026-11-20',1000.00,'Transfer','TRF-884120','Anticipo'),
(11,3,'2026-10-01','2026-10-01', 800.00,'Card',    'MC-7741',   'Anticipo'),
(11,3,'2026-10-01','2026-10-08', 740.00,'Cash',    NULL,        'Liquidación');

-- Verificación rápida
SELECT 'breeds' t, COUNT(*) FROM breeds UNION ALL SELECT 'sizes',COUNT(*) FROM sizes
UNION ALL SELECT 'types_of_people',COUNT(*) FROM types_of_people
UNION ALL SELECT 'people',COUNT(*) FROM people UNION ALL SELECT 'dogs',COUNT(*) FROM dogs
UNION ALL SELECT 'kennels',COUNT(*) FROM kennels UNION ALL SELECT 'dogs_in_kennels',COUNT(*) FROM dogs_in_kennels
UNION ALL SELECT 'treatment_types',COUNT(*) FROM treatment_types UNION ALL SELECT 'treatments',COUNT(*) FROM treatments
UNION ALL SELECT 'roles',COUNT(*) FROM roles UNION ALL SELECT 'users',COUNT(*) FROM users
UNION ALL SELECT 'adoption_requests',COUNT(*) FROM adoption_requests UNION ALL SELECT 'payments',COUNT(*) FROM payments;


-- Acceso a la aplicación: usuario smontano, contraseña admin123 (SHA-256)
UPDATE users SET password_hash = encode(sha256('admin123'::bytea), 'hex')
WHERE username = 'smontano';
