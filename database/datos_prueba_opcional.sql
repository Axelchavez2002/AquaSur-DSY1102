-- Ejecutar SOLO si se quieren registros ficticios de demostración.
-- Los INSERT IGNORE evitan duplicar registros al ejecutar nuevamente.
USE aquasur_db;
START TRANSACTION;
INSERT IGNORE INTO clientes(rut,nombres,apellidos,telefono,correo) VALUES
('12345678-K','Camila','Soto','+56 9 1111 1111','camila@example.com'),
('1234567-8','Diego','Rojas','+56 9 2222 2222','diego@example.com');
INSERT IGNORE INTO ordenes(codigo,rut_cliente,fecha_ingreso,tipo,modalidad,estado) VALUES
('DEMO-001','12345678-K',CURRENT_DATE,'PESO','EXPRES','PENDIENTE'),
('DEMO-002','1234567-8',CURRENT_DATE,'SECO','NORMAL','ENTREGADA');
INSERT IGNORE INTO lavado_peso(codigo,peso_kg)
SELECT codigo,10 FROM ordenes WHERE codigo='DEMO-001' AND tipo='PESO';
INSERT IGNORE INTO lavado_seco(codigo,categoria,cantidad)
SELECT codigo,'CHAQUETA',3 FROM ordenes WHERE codigo='DEMO-002' AND tipo='SECO';
COMMIT;
