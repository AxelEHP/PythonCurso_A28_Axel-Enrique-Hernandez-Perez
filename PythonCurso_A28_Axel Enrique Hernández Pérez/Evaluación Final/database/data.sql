-- ============================================================================
-- Sistema de Renta de Vehiculos - DML Datos Iniciales (PostgreSQL 17)
-- Fase 2: Carga inicial de empleados, categorias, vehiculos, clientes y rentas
-- ============================================================================
-- CREDENCIALES DE PRUEBA PARA LOGIN (TEXTO PLANO - SOLO ENTORNO DE PRUEBAS):
--   1) Usuario: carlos.mendoza | Numero: EMP-001 | Contrasena: Emp2026!      | Rol: EMPLOYEE
--   2) Usuario: ana.torres     | Numero: EMP-002 | Contrasena: Renta2026!    | Rol: EMPLOYEE
--   3) Usuario: luis.ramirez   | Numero: EMP-003 | Contrasena: Vehiculo2026! | Rol: EMPLOYEE
-- Nota: Todos los registros almacenan unicamente el hash BCrypt ($2a$10$...).
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 1. Empleados precargados (Rol unico: EMPLOYEE)
-- ----------------------------------------------------------------------------
INSERT INTO employees (id, employee_number, full_name, birth_date, phone, username, password_hash, role, active)
VALUES
    (1, 'EMP-001', 'Carlos Mendoza Rivera', '1992-04-15', '5551234501', 'carlos.mendoza',
     '$2a$10$sNTONSIT3Q/1og191scvJOyxpbQ1tgRIId4toOHXbS/3jIvPVNd2a', 'EMPLOYEE', TRUE),
    (2, 'EMP-002', 'Ana Sofia Torres Vega', '1995-09-22', '5551234502', 'ana.torres',
     '$2a$10$QWQRNB247NtNhTc0gMsFMegfIiB5SXPfUrpenv840a0uCOjZRWaoy', 'EMPLOYEE', TRUE),
    (3, 'EMP-003', 'Luis Fernando Ramirez Cruz', '1990-11-08', '5551234503', 'luis.ramirez',
     '$2a$10$YZvU640L5H92rKDTQD0uAOSXAOoMlaZ4IpjDSzyIBZgQpwljQgQNS', 'EMPLOYEE', TRUE);

-- ----------------------------------------------------------------------------
-- 2. Categorias de Vehiculos (Economico, Sedan, SUV)
-- ----------------------------------------------------------------------------
INSERT INTO vehicle_categories (id, code, name, description, features, base_daily_rate)
VALUES
    (1, 'ECONOMICO', 'Económico',
     'Vehiculos compactos de bajo consumo de combustible ideales para traslados urbanos.',
     '4-5 pasajeros, transmision manual o automatica, aire acondicionado, rendimiento optimo, cajuela compacta.',
     650.00),
    (2, 'SEDAN', 'Sedán',
     'Vehiculos comodos y espacisos orientados a viajes ejecutivos o recorridos en carretera.',
     '5 pasajeros, transmision automatica, aire acondicionado dual, conectividad Bluetooth/CarPlay, cajuela amplia.',
     950.00),
    (3, 'SUV', 'SUV',
     'Camionetas utilitarias con mayor altura, espacio familiar y capacidad para caminos exigentes.',
     '5-7 pasajeros, transmision automatica, camara de reversa, asistencias de conduccion, amplia capacidad de carga.',
     1450.00);

-- ----------------------------------------------------------------------------
-- 3. Vehiculos de prueba (incluye disponibles, rentado, falla mecanica y mantenimiento)
-- ----------------------------------------------------------------------------
INSERT INTO vehicles (id, category_id, brand, model, model_year, license_plate, color, characteristics, daily_rate, status, status_notes)
VALUES
    (1, 1, 'Nissan', 'March', 2024, 'ABC-101-A', 'Blanco',
     'Motor 1.6L, transmision manual 5 vel., A/C, 5 pasajeros, radio Bluetooth.',
     650.00, 'AVAILABLE', NULL),
    (2, 1, 'Chevrolet', 'Aveo', 2023, 'ABC-102-B', 'Gris Plata',
     'Motor 1.5L, transmision automatica, A/C, 5 pasajeros, frenos ABS, bolsas de aire.',
     690.00, 'AVAILABLE', NULL),
    (3, 2, 'Toyota', 'Corolla', 2024, 'DEF-201-C', 'Azul Marino',
     'Motor 2.0L, transmision CVT, pantalla 8 pulgadas, Apple CarPlay/Android Auto, 5 pasajeros.',
     950.00, 'AVAILABLE', NULL),
    (4, 2, 'Honda', 'Civic', 2023, 'DEF-202-D', 'Negro',
     'Motor 1.5L Turbo, transmision automatica, control crucero adaptativo, piel, 5 pasajeros.',
     1050.00, 'RENTED', 'Asignado actualmente a renta activa RNT-2026-0003.'),
    (5, 3, 'Toyota', 'RAV4', 2024, 'GHI-301-E', 'Rojo',
     'Motor 2.5L, AWD, camara 360, sensores de estacionamiento, 5 pasajeros, cajuela electrica.',
     1450.00, 'AVAILABLE', NULL),
    (6, 3, 'Mazda', 'CX-5', 2023, 'GHI-302-F', 'Gris Titanio',
     'Motor 2.5L, transmision automatica, interiores en piel, quemacocos, 5 pasajeros.',
     1500.00, 'MECHANICAL_FAILURE', 'Falla reportada en sistema de frenos delanteros; pendiente de revision mecanica.'),
    (7, 1, 'Hyundai', 'Grand i10', 2022, 'ABC-103-G', 'Rojo',
     'Motor 1.2L, transmision manual, A/C, 5 pasajeros, direccion electrica.',
     620.00, 'MAINTENANCE', 'Servicio preventivo de los 30,000 km en taller.');

-- ----------------------------------------------------------------------------
-- 4. Clientes de prueba
-- ----------------------------------------------------------------------------
INSERT INTO customers (id, full_name, address, birth_date, phone, active)
VALUES
    (1, 'Mariana Guadalupe Lopez Ortiz', 'Av. Reforma 245, Col. Centro, Ciudad de Mexico', '1991-03-12', '5541122334', TRUE),
    (2, 'Roberto Alejandro Sanchez Diaz', 'Calle Hidalgo 88, Col. Americana, Guadalajara', '1987-07-29', '3339876543', TRUE),
    (3, 'Valeria Beatriz Navarro Morales', 'Blvd. Constitucion 1420, Col. Obispado, Monterrey', '1996-12-03', '8184567890', TRUE),
    (4, 'Javier Eduardo Castillo Herrera', 'Calle 60 No. 310, Col. Centro, Merida', '1984-01-19', '9992345678', TRUE);

-- ----------------------------------------------------------------------------
-- 5. Rentas de prueba (historico + 1 renta activa coherente con vehiculo id=4)
-- ----------------------------------------------------------------------------
INSERT INTO rentals (
    id, rental_code, customer_id, vehicle_id, employee_id, return_employee_id,
    start_date, expected_end_date, actual_return_date,
    daily_rate_applied, planned_days, estimated_total, late_fee_applied, final_total,
    vehicle_status_at_start, vehicle_status_at_return, status, notes
)
VALUES
    -- Renta historica 1: devuelta en tiempo y sin fallas (vehiculo id=1 quedo AVAILABLE)
    (1, 'RNT-2026-0001', 1, 1, 1, 1,
     CURRENT_DATE - 15, CURRENT_DATE - 12, CURRENT_DATE - 12,
     650.00, 3, 1950.00, 0.00, 1950.00,
     'AVAILABLE', 'AVAILABLE', 'RETURNED',
     'Entrega y devolucion sin novedades. Tanque lleno verificado.'),

    -- Renta historica 2: devuelta con 1 dia de retraso (multiplicador mora 1.5x sobre 1450.00 = 2175.00)
    (2, 'RNT-2026-0002', 2, 5, 2, 1,
     CURRENT_DATE - 10, CURRENT_DATE - 8, CURRENT_DATE - 7,
     1450.00, 2, 2900.00, 2175.00, 5075.00,
     'AVAILABLE', 'AVAILABLE', 'RETURNED',
     'Devolucion con 1 dia de retraso; se aplico recargo por mora segun tarifa vigente.'),

    -- Renta activa actual: vinculada al vehiculo id=4 (Honda Civic en estado RENTED)
    (3, 'RNT-2026-0003', 3, 4, 2, NULL,
     CURRENT_DATE - 1, CURRENT_DATE + 3, NULL,
     1050.00, 4, 4200.00, 0.00, NULL,
     'AVAILABLE', NULL, 'ACTIVE',
     'Vehiculo entregado en optimas condiciones con kit de seguridad completo.');

-- ----------------------------------------------------------------------------
-- 6. Sincronizacion de secuencias IDENTITY tras inserciones con ID explicito
-- ----------------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('employees', 'id'), COALESCE((SELECT MAX(id) FROM employees), 1), TRUE);
SELECT setval(pg_get_serial_sequence('customers', 'id'), COALESCE((SELECT MAX(id) FROM customers), 1), TRUE);
SELECT setval(pg_get_serial_sequence('vehicle_categories', 'id'), COALESCE((SELECT MAX(id) FROM vehicle_categories), 1), TRUE);
SELECT setval(pg_get_serial_sequence('vehicles', 'id'), COALESCE((SELECT MAX(id) FROM vehicles), 1), TRUE);
SELECT setval(pg_get_serial_sequence('rentals', 'id'), COALESCE((SELECT MAX(id) FROM rentals), 1), TRUE);

COMMIT;
