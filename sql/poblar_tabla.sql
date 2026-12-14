SET NAMES utf8mb4;
USE taller_ruedolibre;

INSERT INTO ciclistas (rut, nombre_completo, telefono) VALUES
                                                           ('17654321-8', 'Camila Soto Rojas', '987654321'),
                                                           ('15432198-K', 'Matías Valenzuela Pino', '912345678');

INSERT INTO bicicletas (
    orden_trabajo, tipo, marca, aro, material_marco, estado, rut_ciclista,
    tipo_freno, incluye_accesorios, tipo_suspension, cantidad_velocidades
) VALUES
      ('OT-UR0048', 'URBANA', 'Oxford', 28, 'Aluminio', 'En diagnóstico', '17654321-8', 'Disco mecánico', 'Luz y timbre', NULL, NULL),
      ('OT-MT0145', 'MONTANA', 'Trek', 29, 'Carbono', 'En reparación', '17654321-8', NULL, NULL, 'Doble', 12),
      ('OT-UR0049', 'URBANA', 'Bianchi', 26, 'Acero', 'Lista para entrega', '17654321-8', 'V-Brake', 'Solo luz', NULL, NULL),
      ('OT-MT0146', 'MONTANA', 'Specialized', 29, 'Aluminio', 'Entregada', '15432198-K', NULL, NULL, 'Delantera', 10);