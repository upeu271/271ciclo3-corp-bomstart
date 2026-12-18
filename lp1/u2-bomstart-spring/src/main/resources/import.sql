-- Datos de ejemplo. Hibernate ejecuta este archivo después de crear las tablas.
-- S9: primero las categorías, porque cada producto apunta a una (categoria_id).
INSERT INTO categorias (nombre, descripcion) VALUES ('Abarrotes', 'Arroz, azúcar, aceite y otros básicos');
INSERT INTO categorias (nombre, descripcion) VALUES ('Bebidas', 'Agua, gaseosas y jugos');
INSERT INTO categorias (nombre, descripcion) VALUES ('Lácteos', 'Leche, yogur y quesos');
INSERT INTO categorias (nombre, descripcion) VALUES ('Limpieza', 'Detergentes y desinfectantes');
INSERT INTO categorias (nombre, descripcion) VALUES ('Snacks', 'Galletas y bocaditos (todavía sin productos)');
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('ABR-001', 'Arroz superior 5 kg', 'Arroz extra de grano largo', 24.90, 18, TRUE, '2027-03-01', 1);
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('ABR-002', 'Azúcar rubia 1 kg', 'Azúcar rubia doméstica', 4.20, 40, TRUE, '2027-03-01', 1);
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('ABR-003', 'Aceite vegetal 1 L', 'Aceite de soya', 9.50, 4, TRUE, '2027-03-02', 1);
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('BEB-001', 'Agua mineral 625 ml', 'Agua sin gas', 1.80, 60, TRUE, '2027-03-02', 2);
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('BEB-002', 'Gaseosa 1.5 L', 'Bebida gasificada', 6.50, 0, FALSE, '2027-03-03', 2);
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('LAC-001', 'Leche evaporada 400 g', 'Leche evaporada entera', 4.30, 36, TRUE, '2027-03-03', 3);
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('LAC-002', 'Yogur de fresa 1 L', 'Yogur bebible', 7.90, 3, TRUE, '2027-03-04', 3);
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, activo, creado, categoria_id) VALUES ('LIM-001', 'Detergente 900 g', 'Detergente en polvo', 11.40, 15, TRUE, '2027-03-04', 4);
-- S10: ventas de ejemplo (cabecera y detalle). El stock de arriba ya descuenta estas ventas.
INSERT INTO ventas (fecha, cliente, total, vendedor) VALUES ('2027-03-05 10:15:00', 'Cliente varios', 55.20, 'vendedor');
INSERT INTO ventas (fecha, cliente, total, vendedor) VALUES ('2027-03-05 17:40:00', 'María Quispe', 34.20, 'vendedor');
INSERT INTO ventas (fecha, cliente, total, vendedor) VALUES ('2027-03-08 09:05:00', 'Bodega San Martín', 130.00, 'admin');
INSERT INTO ventas (fecha, cliente, total, vendedor) VALUES ('2027-03-10 18:20:00', 'Cliente varios', 26.60, 'vendedor');
INSERT INTO ventas (fecha, cliente, total, vendedor) VALUES ('2027-03-12 12:00:00', 'José Mamani', 42.10, 'admin');
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (1, 1, 2, 24.90, 49.80);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (1, 4, 3, 1.80, 5.40);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (2, 6, 6, 4.30, 25.80);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (2, 2, 2, 4.20, 8.40);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (3, 1, 4, 24.90, 99.60);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (3, 3, 2, 9.50, 19.00);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (3, 8, 1, 11.40, 11.40);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (4, 4, 6, 1.80, 10.80);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (4, 7, 2, 7.90, 15.80);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (5, 6, 4, 4.30, 17.20);
INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (5, 1, 1, 24.90, 24.90);
-- S13: usuarios. La contraseña se guarda como hash BCrypt, NUNCA en texto plano.
-- admin / admin123 (ADMIN) · vendedor / vendedor123 (VENDEDOR) · lucia / lucia1234 (VENDEDOR desactivada)
INSERT INTO usuarios (username, password, nombre, rol, activo) VALUES ('admin', '$2a$10$jXqdSdWk0WM8WMhVlBLj8.Bx3tD5qH99lce9cl7URbVbj2zbZcUqS', 'Administrador BomStart', 'ADMIN', TRUE);
INSERT INTO usuarios (username, password, nombre, rol, activo) VALUES ('vendedor', '$2a$10$SYHOkmypBXHcQ7l0vAVxnevyQBkWTL3bhAJbISgXXtOkmPNftkHEm', 'Vendedor de turno', 'VENDEDOR', TRUE);
INSERT INTO usuarios (username, password, nombre, rol, activo) VALUES ('lucia', '$2a$10$RQ9.d62BQGrzbIUpDtRH/eh5Zonb3ZnWz6C6rBwXzmRdRydCBSY0C', 'Lucía Condori', 'VENDEDOR', FALSE);
