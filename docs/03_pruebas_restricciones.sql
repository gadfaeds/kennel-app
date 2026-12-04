-- =====================================================================
-- 03_pruebas_restricciones.sql
-- Ejecuta cada sentencia POR SEPARADO (selecciónala y F5).
-- TODAS deben fallar; toma captura del mensaje de error de cada una.
-- =====================================================================

-- 1) CHECK: peso no positivo
INSERT INTO dogs (breed_code, size_code, name, weight) VALUES ('LAB','MD','Prueba',-3);

-- 2) CHECK: valor fuera del dominio ('Y','N')
INSERT INTO dogs (breed_code, size_code, name, abandoned_yn) VALUES ('LAB','MD','Prueba','X');

-- 3) FK: raza inexistente
INSERT INTO dogs (breed_code, size_code, name) VALUES ('XXX','MD','Prueba');

-- 4) CHECK: fecha de fin anterior a la de inicio
INSERT INTO dogs_in_kennels (dog_id, kennel_id, date_from, date_to) VALUES (4,1,'2026-12-10','2026-12-01');

-- 5) PK compuesta duplicada
INSERT INTO dogs_in_kennels (dog_id, kennel_id, date_from) VALUES (1,1,'2026-10-20');

-- 6) FK compuesta: pago a una estancia que no existe
INSERT INTO payments (dog_id, kennel_id, date_from, payment_amount) VALUES (1,1,'2020-01-01',100);

-- 7) CHECK: pago en cero
INSERT INTO payments (dog_id, kennel_id, date_from, payment_amount) VALUES (1,1,'2026-10-20',0);

-- 8) CHECK: estado de solicitud no permitido
INSERT INTO adoption_requests (dog_id, person_id, request_status) VALUES (3,5,'Maybe');

-- 9) UNIQUE: una persona con dos cuentas
INSERT INTO users (person_id, role_id, username, password_hash) VALUES (5,4,'alopez2','x');

-- 10) ON DELETE RESTRICT: borrar una raza en uso
DELETE FROM breeds WHERE breed_code = 'LAB';

-- Para demostrar los DEFAULT (esta sí funciona; luego puedes borrarla):
INSERT INTO adoption_requests (dog_id, person_id) VALUES (10,12);
SELECT request_status, request_date FROM adoption_requests ORDER BY request_id DESC LIMIT 1;
-- Resultado esperado: 'Pending' y la fecha de hoy.
DELETE FROM adoption_requests WHERE request_id = (SELECT MAX(request_id) FROM adoption_requests);

-- Consulta de saldos pendientes (vista)
SELECT * FROM v_saldos_pendientes WHERE saldo_pendiente > 0;
