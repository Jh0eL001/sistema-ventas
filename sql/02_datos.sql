USE sistema_ventas;

INSERT INTO usuarios (id, nombre_usuario, contrasena, rol, activo) VALUES
(1, 'admin', '1234', 'ADMINISTRADOR', 1),
(2, 'almacen', '1234', 'ALMACEN', 1),
(3, 'anfitrion', '1234', 'ANFITRION', 1),
(4, 'tienda', '1234', 'TIENDA', 1),
(5, 'comercial', '1234', 'COMERCIAL', 1);

INSERT INTO categorias (id, nombre, stock_minimo_alerta) VALUES
(1, 'Poleras y Blusas', 10),
(2, 'Pantalones y Jeans', 8),
(3, 'Chamarras y Abrigos', 5),
(4, 'Vestidos y Faldas', 6),
(5, 'Calzado y Accesorios', 12);

INSERT INTO cajas (id, numero_remision, proveedor, cantidad_declarada, cant_daniados, cant_faltantes, cant_sobrantes, estado, fecha_recepcion) VALUES
(1, 'REM-2026-01', 'Distribuidora Textil La Paz', 20, 0, 0, 0, 'clasificada', DATE_SUB(NOW(), INTERVAL 55 DAY)),
(2, 'REM-2026-02', 'Distribuidora Textil La Paz', 20, 1, 0, 0, 'clasificada', DATE_SUB(NOW(), INTERVAL 48 DAY)),
(3, 'REM-2026-03', 'Importadora Andina S.R.L.', 20, 0, 1, 0, 'clasificada', DATE_SUB(NOW(), INTERVAL 38 DAY)),
(4, 'REM-2026-04', 'Importadora Andina S.R.L.', 20, 0, 0, 1, 'clasificada', DATE_SUB(NOW(), INTERVAL 25 DAY)),
(5, 'REM-2026-05', 'Confecciones del Valle', 20, 1, 0, 0, 'clasificada', DATE_SUB(NOW(), INTERVAL 15 DAY)),
(6, 'REM-2026-06', 'Confecciones del Valle', 20, 0, 0, 0, 'en_clasificacion', DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO productos (id, caja_id, categoria_id, codigo, nombre, material, peso, calidad, costo, precio, foto, estado, stock, stock_apartado, fecha_creacion) VALUES
(1, 1, 1, 'PRD-001', 'Polera Oversize Algodón Blanca', 'Algodón', 0.25, 'Primera', 35.00, 65.00, 'sin_foto.png', 'disponible', 25, 0, DATE_SUB(NOW(), INTERVAL 55 DAY)),
(2, 1, 2, 'PRD-002', 'Jean Mom Fit Clásico Azul', 'Denim', 0.55, 'Primera', 75.00, 135.00, 'sin_foto.png', 'disponible', 18, 0, DATE_SUB(NOW(), INTERVAL 55 DAY)),
(3, 2, 3, 'PRD-003', 'Chamarra Rompevientos Urbana', 'Poliéster', 0.60, 'Primera', 95.00, 170.00, 'sin_foto.png', 'disponible', 14, 0, DATE_SUB(NOW(), INTERVAL 48 DAY)),
(4, 2, 1, 'PRD-004', 'Blusa Casual Manga Larga', 'Lino', 0.20, 'Primera', 45.00, 85.00, 'sin_foto.png', 'disponible', 20, 0, DATE_SUB(NOW(), INTERVAL 48 DAY)),
(5, 3, 4, 'PRD-005', 'Vestido Midi Floral Verano', 'Viscosa', 0.35, 'Primera', 65.00, 120.00, 'sin_foto.png', 'disponible', 15, 0, DATE_SUB(NOW(), INTERVAL 38 DAY)),
(6, 3, 2, 'PRD-006', 'Pantalón Cargo Gabardina Beige', 'Gabardina', 0.50, 'Segunda', 80.00, 145.00, 'sin_foto.png', 'disponible', 16, 0, DATE_SUB(NOW(), INTERVAL 38 DAY)),
(7, 4, 1, 'PRD-007', 'Sudadera Básica Unisex Gris', 'Franela', 0.45, 'Primera', 55.00, 98.00, 'sin_foto.png', 'disponible', 22, 0, DATE_SUB(NOW(), INTERVAL 25 DAY)),
(8, 4, 4, 'PRD-008', 'Falda Plisada Ejecutiva Negra', 'Poliéster', 0.30, 'Primera', 48.00, 90.00, 'sin_foto.png', 'disponible', 12, 0, DATE_SUB(NOW(), INTERVAL 25 DAY)),
(9, 5, 5, 'PRD-009', 'Tenis Urbanos Blancos', 'Sintético', 0.85, 'Primera', 110.00, 195.00, 'sin_foto.png', 'disponible', 10, 0, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(10, 5, 3, 'PRD-010', 'Cárdigan Tejido Ligero Camel', 'Hilo Acrílico', 0.40, 'Primera', 60.00, 110.00, 'sin_foto.png', 'disponible', 15, 0, DATE_SUB(NOW(), INTERVAL 15 DAY));

INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, fecha_movimiento, usuario_id) VALUES
(1, 'entrada', 33, 'Ingreso inicial caja REM-2026-01', DATE_SUB(NOW(), INTERVAL 55 DAY), 2),
(2, 'entrada', 24, 'Ingreso inicial caja REM-2026-01', DATE_SUB(NOW(), INTERVAL 55 DAY), 2),
(3, 'entrada', 20, 'Ingreso inicial caja REM-2026-02', DATE_SUB(NOW(), INTERVAL 48 DAY), 2),
(4, 'entrada', 24, 'Ingreso inicial caja REM-2026-02', DATE_SUB(NOW(), INTERVAL 48 DAY), 2),
(5, 'entrada', 21, 'Ingreso inicial caja REM-2026-03', DATE_SUB(NOW(), INTERVAL 38 DAY), 2),
(6, 'entrada', 20, 'Ingreso inicial caja REM-2026-03', DATE_SUB(NOW(), INTERVAL 38 DAY), 2),
(7, 'entrada', 24, 'Ingreso inicial caja REM-2026-04', DATE_SUB(NOW(), INTERVAL 25 DAY), 2),
(8, 'entrada', 12, 'Ingreso inicial caja REM-2026-04', DATE_SUB(NOW(), INTERVAL 25 DAY), 2),
(9, 'entrada', 17, 'Ingreso inicial caja REM-2026-05', DATE_SUB(NOW(), INTERVAL 15 DAY), 2),
(10, 'entrada', 19, 'Ingreso inicial caja REM-2026-05', DATE_SUB(NOW(), INTERVAL 15 DAY), 2),
(3, 'merma', 1, 'Prenda con falla de costura en revisión', DATE_SUB(NOW(), INTERVAL 47 DAY), 2),
(6, 'merma', 1, 'Mancha de fábrica detectada en almacén', DATE_SUB(NOW(), INTERVAL 37 DAY), 2);

INSERT INTO clientes (id, nombre, ci, telefono, direccion, email, clasificacion) VALUES
(1, 'María Elena Quispe Mamani', '7845123 CB', '71452369', 'Av. América #450, Cochabamba', 'maria.quispe@gmail.com', 'VIP'),
(2, 'Carlos Alberto Condori Flores', '6598741 LP', '76985412', 'Calle Sucre #120, Zona Central', 'ccondori@hotmail.com', 'frecuente'),
(3, 'Valeria Torrico Gómez', '8451290 CB', '68541230', 'Av. Blanco Galindo Km 4', 'vtorrico@gmail.com', 'VIP'),
(4, 'Jorge Luis Rojas Mendoza', '5412896 SC', '72214589', 'Calle España #312', 'jorge.rojas@yahoo.com', 'frecuente'),
(5, 'Andrea Camila Vargas Siles', '9123456 CB', '65321478', 'Av. Heroínas #890', 'andrea.vargas@gmail.com', 'ocasional'),
(6, 'Luis Fernando Choque Nina', '6321478 OR', '70745896', 'Calle Baptista #210', 'lchoque@outlook.com', 'ocasional');

INSERT INTO lives (id, titulo, anfitrion, fecha_inicio, hora_inicio, hora_fin, estado) VALUES
(1, 'Liquidación Otoño-Invierno', 'Camila Rojas', DATE_SUB(CURDATE(), INTERVAL 40 DAY), '19:00:00', '21:00:00', 'FINALIZADO'),
(2, 'Noche de Jeans y Chamarras', 'Valeria Méndez', DATE_SUB(CURDATE(), INTERVAL 20 DAY), '20:00:00', '22:00:00', 'FINALIZADO'),
(3, 'Especial Fin de Mes Moda Urbana', 'Camila Rojas', DATE_SUB(CURDATE(), INTERVAL 7 DAY), '19:30:00', '21:30:00', 'FINALIZADO'),
(4, 'Live Nocturno Ofertas Flash', 'Camila Rojas', CURDATE(), '19:00:00', '23:30:00', 'EN_CURSO'),
(5, 'Previa Fin de Semana Fashion', 'Valeria Méndez', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '20:00:00', '22:00:00', 'PROGRAMADO');

INSERT INTO ventas_live (live_id, producto_nombre, cantidad, precio_unitario, tipo, fecha_hora) VALUES
(1, 'Jean Mom Fit Clásico Azul', 3, 135.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 40 DAY)),
(1, 'Chamarra Rompevientos Urbana', 2, 170.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 40 DAY)),
(2, 'Vestido Midi Floral Verano', 4, 120.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(2, 'Pantalón Cargo Gabardina Beige', 2, 145.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(3, 'Tenis Urbanos Blancos', 3, 195.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(3, 'Polera Oversize Algodón Blanca', 5, 65.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 7 DAY));

INSERT INTO pedidos (id, cliente_id, fecha, estado, subtotal, costo_envio, total, modalidad_entrega, detalle_entrega) VALUES
(1, 1, DATE_SUB(NOW(), INTERVAL 35 DAY), 'entregado', 405.00, 0.00, 405.00, 'RECOJO_TIENDA', 'Retira: María Elena Quispe - CI: 7845123 CB'),
(2, 1, DATE_SUB(NOW(), INTERVAL 18 DAY), 'entregado', 680.00, 25.00, 705.00, 'DEPOSITO_ENVIO', 'Envío interdepartamental La Paz - Comprobante #9981'),
(3, 2, DATE_SUB(NOW(), INTERVAL 28 DAY), 'entregado', 340.00, 10.00, 350.00, 'PUNTO_FIJO', 'Plaza Colón - Sábado 15:00'),
(4, 3, DATE_SUB(NOW(), INTERVAL 14 DAY), 'entregado', 585.00, 15.00, 600.00, 'DEPOSITO_ENVIO', 'Delivery Zona Norte Cochabamba'),
(5, 3, DATE_SUB(NOW(), INTERVAL 5 DAY), 'entregado', 520.00, 0.00, 520.00, 'RECOJO_TIENDA', 'Retira: Valeria Torrico - CI: 8451290 CB'),
(6, 4, DATE_SUB(NOW(), INTERVAL 9 DAY), 'enviado', 290.00, 15.00, 305.00, 'PUNTO_FIJO', 'El Prado Esq. Reza - Viernes 17:30'),
(7, 5, DATE_SUB(NOW(), INTERVAL 2 DAY), 'preparacion', 240.00, 0.00, 240.00, 'RECOJO_TIENDA', 'Retira: Andrea Vargas - CI: 9123456 CB');

INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario) VALUES
(1, 2, 3, 135.00),
(2, 3, 4, 170.00),
(3, 3, 2, 170.00),
(4, 9, 3, 195.00),
(5, 1, 8, 65.00),
(6, 6, 2, 145.00),
(7, 5, 2, 120.00);

INSERT INTO pagos_tienda (pedido_id, numero_transaccion, metodo_pago, monto_pagado, fecha_pago) VALUES
(1, 'TRX-2026-0001', 'QR Simple', 405.00, DATE_SUB(NOW(), INTERVAL 35 DAY)),
(2, 'TRX-2026-0002', 'Transferencia Bancaria', 705.00, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(3, 'TRX-2026-0003', 'QR Simple', 350.00, DATE_SUB(NOW(), INTERVAL 28 DAY)),
(4, 'TRX-2026-0004', 'Transferencia Bancaria', 600.00, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(5, 'TRX-2026-0005', 'QR Simple', 520.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, 'TRX-2026-0006', 'QR Simple', 305.00, DATE_SUB(NOW(), INTERVAL 9 DAY)),
(7, 'TRX-2026-0007', 'QR Simple', 240.00, DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO reclamos (pedido_id, cliente_id, descripcion, estado, fecha_reclamo) VALUES
(3, 2, 'Solicita cambio de talla M a talla L en chamarra', 'RESUELTO', DATE_SUB(NOW(), INTERVAL 26 DAY)),
(6, 4, 'Consulta por horario exacto de entrega en punto fijo', 'ABIERTO', DATE_SUB(NOW(), INTERVAL 8 DAY));

INSERT INTO promociones (nombre, alcance, tipo_promocion, valor, producto_id, categoria_id, monto_minimo, fecha_inicio, fecha_fin, activa, prioridad, tipo_vigencia, live_id) VALUES
('Descuento Temporada Jeans 15%', 'CATEGORIA', 'PORCENTUAL', 15.00, NULL, 2, NULL, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 1, 2, 'FECHAS', NULL),
('Oferta Especial Live Nocturno Bs. 20', 'GLOBAL', 'FIJO', 20.00, NULL, NULL, 150.00, NULL, NULL, 1, 1, 'LIVE', 4),
('2x1 Poleras Básicas', 'PRODUCTO', '2X1', 0.00, 1, NULL, NULL, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 1, 3, 'FECHAS', NULL);

INSERT INTO cupones (codigo, tipo_descuento, valor_descuento, usos_maximos, usos_por_cliente, monto_minimo, estado) VALUES
('BIENVENIDO10', 'PORCENTUAL', 10.00, 100, 1, 100.00, 'ACTIVO'),
('MODA2026', 'FIJO', 25.00, 50, 2, 200.00, 'ACTIVO'),
('VIP50', 'FIJO', 50.00, 30, 1, 400.00, 'ACTIVO');