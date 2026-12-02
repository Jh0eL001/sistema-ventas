CREATE DATABASE IF NOT EXISTS sistema_ventas;
USE sistema_ventas;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS reclamos;
DROP TABLE IF EXISTS pagos_tienda;
DROP TABLE IF EXISTS pedido_detalle;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS ventas_live;
DROP TABLE IF EXISTS promocion_detalle;
DROP TABLE IF EXISTS promociones;
DROP TABLE IF EXISTS cupones;
DROP TABLE IF EXISTS movimientos_inventario;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS categorias;
DROP TABLE IF EXISTS cajas;
DROP TABLE IF EXISTS lives;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS usuarios;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE cajas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero_remision VARCHAR(50) NOT NULL UNIQUE,
    proveedor VARCHAR(100) NOT NULL,
    cantidad_declarada INT NOT NULL,
    cant_daniados INT DEFAULT 0,
    cant_faltantes INT DEFAULT 0,
    cant_sobrantes INT DEFAULT 0,
    estado VARCHAR(30) NOT NULL DEFAULT 'recibida',
    fecha_recepcion DATETIME NOT NULL
);

CREATE TABLE categorias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    stock_minimo_alerta INT NOT NULL DEFAULT 5
);

CREATE TABLE productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    caja_id INT NOT NULL,
    categoria_id INT NULL,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    material VARCHAR(50),
    peso DECIMAL(8,2),
    calidad VARCHAR(30),
    costo DECIMAL(10,2) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    foto VARCHAR(255),
    estado VARCHAR(20) DEFAULT 'disponible',
    stock INT DEFAULT 0,
    stock_apartado INT DEFAULT 0,
    fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prod_caja FOREIGN KEY (caja_id) REFERENCES cajas(id)
);

CREATE TABLE movimientos_inventario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    producto_id INT NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    fecha_movimiento DATETIME DEFAULT CURRENT_TIMESTAMP,
    usuario_id INT NOT NULL,
    CONSTRAINT fk_mov_producto FOREIGN KEY (producto_id) REFERENCES productos(id),
    CONSTRAINT fk_mov_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE lives (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    anfitrion VARCHAR(100) NOT NULL,
    fecha_inicio DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME,
    estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADO'
);

CREATE TABLE ventas_live (
    id INT AUTO_INCREMENT PRIMARY KEY,
    live_id INT NOT NULL,
    producto_nombre VARCHAR(100) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    fecha_hora DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_venta_live FOREIGN KEY (live_id) REFERENCES lives(id)
);

CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ci VARCHAR(20) NOT NULL UNIQUE,
    telefono VARCHAR(20),
    direccion VARCHAR(255),
    email VARCHAR(100),
    clasificacion VARCHAR(20) NOT NULL DEFAULT 'ocasional'
);

CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    costo_envio DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    modalidad_entrega VARCHAR(30) NOT NULL DEFAULT 'RECOJO_TIENDA',
    detalle_entrega VARCHAR(255) NULL,
    fecha_limite_deposito DATETIME NULL,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

CREATE TABLE pedido_detalle (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_ped_det_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    CONSTRAINT fk_ped_det_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
);

CREATE TABLE pagos_tienda (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    numero_transaccion VARCHAR(60) NOT NULL UNIQUE,
    metodo_pago VARCHAR(40) NOT NULL,
    monto_pagado DECIMAL(10,2) NOT NULL,
    fecha_pago DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pago_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
);

CREATE TABLE reclamos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    cliente_id INT NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ABIERTO',
    fecha_reclamo DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rec_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
    CONSTRAINT fk_rec_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

CREATE TABLE promociones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    alcance VARCHAR(30) NOT NULL,
    tipo_promocion VARCHAR(30) NOT NULL,
    valor DECIMAL(10,2) DEFAULT 0.00,
    producto_id INT NULL,
    categoria_id INT NULL,
    monto_minimo DECIMAL(10,2) NULL,
    fecha_inicio DATE NULL,
    fecha_fin DATE NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    prioridad INT NOT NULL DEFAULT 1,
    tipo_vigencia VARCHAR(20) DEFAULT 'FECHAS',
    live_id INT NULL,
    CONSTRAINT fk_promo_prod FOREIGN KEY (producto_id) REFERENCES productos(id),
    CONSTRAINT fk_promo_cat FOREIGN KEY (categoria_id) REFERENCES categorias(id),
    CONSTRAINT fk_promo_live FOREIGN KEY (live_id) REFERENCES lives(id)
);

CREATE TABLE promocion_detalle (
    id INT AUTO_INCREMENT PRIMARY KEY,
    promocion_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_det_promo FOREIGN KEY (promocion_id) REFERENCES promociones(id) ON DELETE CASCADE,
    CONSTRAINT fk_det_prod FOREIGN KEY (producto_id) REFERENCES productos(id)
);

CREATE TABLE cupones (
    id_cupon INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    tipo_descuento VARCHAR(30) NOT NULL,
    valor_descuento DECIMAL(10,2) NOT NULL,
    usos_maximos INT NOT NULL,
    usos_por_cliente INT NOT NULL,
    monto_minimo DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
);
```[cite: 4]

---

### 3. Archivo 2: `sql/02_datos_simulados.sql` (Población Inicial y Datos de 2 Meses)

```sql
USE sistema_ventas;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE reclamos;
TRUNCATE TABLE pagos_tienda;
TRUNCATE TABLE pedido_detalle;
TRUNCATE TABLE pedidos;
TRUNCATE TABLE ventas_live;
TRUNCATE TABLE promocion_detalle;
TRUNCATE TABLE promociones;
TRUNCATE TABLE cupones;
TRUNCATE TABLE movimientos_inventario;
TRUNCATE TABLE productos;
TRUNCATE TABLE cajas;
TRUNCATE TABLE categorias;
TRUNCATE TABLE lives;
TRUNCATE TABLE clientes;
TRUNCATE TABLE usuarios;

SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO usuarios (nombre_usuario, contrasena, rol, activo) VALUES
('admin', '1234', 'ADMINISTRADOR', 1),
('almacen', '1234', 'ALMACEN', 1),
('anfitrion', '1234', 'ANFITRION', 1),
('tienda', '1234', 'TIENDA', 1),
('comercial', '1234', 'COMERCIAL', 1);

INSERT INTO categorias (id, nombre, stock_minimo_alerta) VALUES
(1, 'Poleras y Blusas', 10),
(2, 'Pantalones y Jeans', 8),
(3, 'Chamarras y Abrigos', 5),
(4, 'Vestidos y Faldas', 6),
(5, 'Calzado y Accesorios', 12);

INSERT INTO clientes (nombre, ci, telefono, direccion, email, clasificacion) VALUES
('María Elena Quispe Mamani', '7845123 CB', '71452369', 'Av. América #450, Cochabamba', 'maria.quispe@gmail.com', 'ocasional'),
('Carlos Alberto Condori Flores', '6598741 LP', '76985412', 'Calle Sucre #120, Zona Central', 'ccondori@hotmail.com', 'ocasional'),
('Valeria Torrico Gómez', '8451290 CB', '68541230', 'Av. Blanco Galindo Km 4', 'vtorrico@gmail.com', 'ocasional'),
('Jorge Luis Rojas Mendoza', '5412896 SC', '72214589', 'Calle España #312', 'jorge.rojas@yahoo.com', 'ocasional'),
('Andrea Camila Vargas Siles', '9123456 CB', '65321478', 'Av. Heroínas #890', 'andrea.vargas@gmail.com', 'ocasional'),
('Luis Fernando Choque Nina', '6321478 OR', '70745896', 'Calle Baptista #210', 'lchoque@outlook.com', 'ocasional'),
('Sofía Alejandra Fernández Paz', '8745632 CB', '75963214', 'Av. Salamanca #640', 'sofia.fernandez@gmail.com', 'ocasional'),
('Diego Armando Paredes Claure', '5987412 CB', '69852147', 'Av. Pando #115', 'dparedes@gmail.com', 'ocasional'),
('Natalia Belén Guzmán Ortiz', '9365214 LP', '71789654', 'Calle Colombia #505', 'natalia.guzman@hotmail.com', 'ocasional'),
('Rodrigo Alejandro Terceros Arce', '7123698 CB', '67412589', 'Av. Uyuni #730', 'rterceros@gmail.com', 'ocasional'),
('Gabriela Patricia Mendoza Soliz', '8258963 CB', '76412398', 'Av. Circunvalación Norte', 'gaby.mendoza@gmail.com', 'ocasional'),
('Mauricio Sebastián Arze Veizaga', '6951753 CB', '72789456', 'Calle Jordán #418', 'marze@gmail.com', 'ocasional');

DELIMITER //

DROP PROCEDURE IF EXISTS poblar_datos_dos_meses //

CREATE PROCEDURE poblar_datos_dos_meses()
BEGIN
    DECLARE v_prov_idx INT DEFAULT 1;
    DECLARE v_caja_idx INT DEFAULT 1;
    DECLARE v_prod_idx INT DEFAULT 1;
    DECLARE v_caja_id INT;
    DECLARE v_prod_id INT;
    DECLARE v_cat_id INT;
    DECLARE v_proveedor VARCHAR(100);
    DECLARE v_remision VARCHAR(50);
    DECLARE v_prenda VARCHAR(100);
    DECLARE v_material VARCHAR(50);
    DECLARE v_calidad VARCHAR(30);
    DECLARE v_costo DECIMAL(10,2);
    DECLARE v_precio DECIMAL(10,2);
    DECLARE v_stock_ini INT;
    DECLARE v_dias_atras INT;
    DECLARE v_contador_global INT DEFAULT 1;

    WHILE v_prov_idx <= 3 DO
        IF v_prov_idx = 1 THEN
            SET v_proveedor = 'Distribuidora Textil La Paz';
        ELSEIF v_prov_idx = 2 THEN
            SET v_proveedor = 'Importadora Andina S.R.L.';
        ELSE
            SET v_proveedor = 'Confecciones del Valle';
        END IF;

        SET v_caja_idx = 1;
        WHILE v_caja_idx <= 10 DO
            SET v_dias_atras = 60 - ((v_prov_idx - 1) * 18 + v_caja_idx * 2);
            IF v_dias_atras < 1 THEN
                SET v_dias_atras = 1;
            END IF;

            SET v_remision = CONCAT('REM-2026-', LPAD(v_prov_idx, 2, '0'), '-', LPAD(v_caja_idx, 3, '0'));

            INSERT INTO cajas (numero_remision, proveedor, cantidad_declarada, cant_daniados, cant_faltantes, cant_sobrantes, estado, fecha_recepcion)
            VALUES (
                v_remision,
                v_proveedor,
                20,
                IF(v_caja_idx % 4 = 0, 1, 0),
                IF(v_caja_idx % 5 = 0, 1, 0),
                IF(v_caja_idx % 6 = 0, 1, 0),
                'clasificada',
                DATE_SUB(NOW(), INTERVAL v_dias_atras DAY)
            );

            SET v_caja_id = LAST_INSERT_ID();
            SET v_prod_idx = 1;

            WHILE v_prod_idx <= 20 DO
                SET v_cat_id = ((v_contador_global - 1) % 5) + 1;

                CASE (v_contador_global % 10)
                    WHEN 0 THEN SET v_prenda = 'Polera Oversize Algodón'; SET v_material = 'Algodón'; SET v_costo = 35.00; SET v_precio = 65.00;
                    WHEN 1 THEN SET v_prenda = 'Jean Mom Fit Clásico'; SET v_material = 'Denim'; SET v_costo = 75.00; SET v_precio = 135.00;
                    WHEN 2 THEN SET v_prenda = 'Chamarra Rompevientos Urbana'; SET v_material = 'Poliéster'; SET v_costo = 95.00; SET v_precio = 170.00;
                    WHEN 3 THEN SET v_prenda = 'Blusa Casual Manga Larga'; SET v_material = 'Lino'; SET v_costo = 45.00; SET v_precio = 85.00;
                    WHEN 4 THEN SET v_prenda = 'Vestido Midi Floral'; SET v_material = 'Viscosa'; SET v_costo = 65.00; SET v_precio = 120.00;
                    WHEN 5 THEN SET v_prenda = 'Pantalón Cargo Gabardina'; SET v_material = 'Gabardina'; SET v_costo = 80.00; SET v_precio = 145.00;
                    WHEN 6 THEN SET v_prenda = 'Sudadera Básica Unisex'; SET v_material = 'Franela'; SET v_costo = 55.00; SET v_precio = 98.00;
                    WHEN 7 THEN SET v_prenda = 'Falda Plisada Ejecutiva'; SET v_material = 'Poliéster'; SET v_costo = 48.00; SET v_precio = 90.00;
                    WHEN 8 THEN SET v_prenda = 'Tenis Urbanos Blancos'; SET v_material = 'Sintético'; SET v_costo = 110.00; SET v_precio = 195.00;
                    ELSE SET v_prenda = 'Cárdigan Tejido Ligero'; SET v_material = 'Hilo Acrílico'; SET v_costo = 60.00; SET v_precio = 110.00;
                END CASE;

                SET v_calidad = IF(v_prod_idx % 4 = 0, 'Segunda', 'Primera');
                SET v_stock_ini = 12 + (v_prod_idx % 9);

                INSERT INTO productos (caja_id, categoria_id, codigo, nombre, material, peso, calidad, costo, precio, foto, estado, stock, stock_apartado, fecha_creacion)
                VALUES (
                    v_caja_id,
                    v_cat_id,
                    CONCAT('PRD-', LPAD(v_contador_global, 4, '0')),
                    CONCAT(v_prenda, ' #', v_contador_global),
                    v_material,
                    0.45,
                    v_calidad,
                    v_costo,
                    v_precio,
                    'sin_foto.png',
                    'disponible',
                    v_stock_ini,
                    0,
                    DATE_SUB(NOW(), INTERVAL v_dias_atras DAY)
                );

                SET v_prod_id = LAST_INSERT_ID();

                INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, fecha_movimiento, usuario_id)
                VALUES (
                    v_prod_id,
                    'entrada',
                    v_stock_ini,
                    CONCAT('Ingreso inicial por clasificación de caja ', v_remision),
                    DATE_SUB(NOW(), INTERVAL v_dias_atras DAY),
                    2
                );

                IF v_contador_global % 15 = 0 THEN
                    INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, fecha_movimiento, usuario_id)
                    VALUES (
                        v_prod_id,
                        'merma',
                        1,
                        'Prenda con falla de costura detectada en revisión',
                        DATE_SUB(NOW(), INTERVAL GREATEST(1, v_dias_atras - 1) DAY),
                        2
                    );
                END IF;

                SET v_contador_global = v_contador_global + 1;
                SET v_prod_idx = v_prod_idx + 1;
            END WHILE;

            SET v_caja_idx = v_caja_idx + 1;
        END WHILE;

        SET v_prov_idx = v_prov_idx + 1;
    END WHILE;
END //

DELIMITER ;

CALL poblar_datos_dos_meses();
DROP PROCEDURE IF EXISTS poblar_datos_dos_meses;

INSERT INTO lives (titulo, anfitrion, fecha_inicio, hora_inicio, hora_fin, estado) VALUES
('Liquidación Otoño-Invierno', 'Camila Rojas', DATE_SUB(CURDATE(), INTERVAL 45 DAY), '19:00:00', '21:00:00', 'FINALIZADO'),
('Noche de Jeans y Chamarras', 'Valeria Méndez', DATE_SUB(CURDATE(), INTERVAL 30 DAY), '20:00:00', '22:00:00', 'FINALIZADO'),
('Especial Fin de Mes Moda Urbana', 'Camila Rojas', DATE_SUB(CURDATE(), INTERVAL 15 DAY), '19:30:00', '21:30:00', 'FINALIZADO'),
('Estrenos de Temporada en Vivo', 'Valeria Méndez', DATE_SUB(CURDATE(), INTERVAL 5 DAY), '20:00:00', '22:00:00', 'FINALIZADO'),
('Live Nocturno Ofertas Flash', 'Camila Rojas', CURDATE(), '19:00:00', '23:30:00', 'EN_CURSO'),
('Previa Fin de Semana Fashion', 'Valeria Méndez', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '20:00:00', '22:00:00', 'PROGRAMADO');

INSERT INTO ventas_live (live_id, producto_nombre, cantidad, precio_unitario, tipo, fecha_hora) VALUES
(1, 'Jean Mom Fit Clásico #2', 3, 135.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 45 DAY)),
(1, 'Chamarra Rompevientos Urbana #3', 2, 170.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 45 DAY)),
(2, 'Vestido Midi Floral #5', 4, 120.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 30 DAY)),
(2, 'Pantalón Cargo Gabardina #6', 2, 145.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 30 DAY)),
(3, 'Tenis Urbanos Blancos #9', 3, 195.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 15 DAY)),
(3, 'Polera Oversize Algodón #11', 5, 65.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 15 DAY)),
(4, 'Cárdigan Tejido Ligero #10', 3, 110.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(4, 'Blusa Casual Manga Larga #4', 4, 85.00, 'VENTA', DATE_SUB(NOW(), INTERVAL 5 DAY));

INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, fecha_movimiento, usuario_id) VALUES
(2, 'salida', 3, 'Venta en Live #1', DATE_SUB(NOW(), INTERVAL 45 DAY), 3),
(3, 'salida', 2, 'Venta en Live #1', DATE_SUB(NOW(), INTERVAL 45 DAY), 3),
(5, 'salida', 4, 'Venta en Live #2', DATE_SUB(NOW(), INTERVAL 30 DAY), 3),
(6, 'salida', 2, 'Venta en Live #2', DATE_SUB(NOW(), INTERVAL 30 DAY), 3),
(9, 'salida', 3, 'Venta en Live #3', DATE_SUB(NOW(), INTERVAL 15 DAY), 3),
(11, 'salida', 5, 'Venta en Live #3', DATE_SUB(NOW(), INTERVAL 15 DAY), 3),
(10, 'salida', 3, 'Venta en Live #4', DATE_SUB(NOW(), INTERVAL 5 DAY), 3),
(4, 'salida', 4, 'Venta en Live #4', DATE_SUB(NOW(), INTERVAL 5 DAY), 3);

INSERT INTO pedidos (id, cliente_id, fecha, estado, subtotal, costo_envio, total, modalidad_entrega, detalle_entrega) VALUES
(1, 1, DATE_SUB(NOW(), INTERVAL 40 DAY), 'entregado', 405.00, 0.00, 405.00, 'RECOJO_TIENDA', 'Retira: María Elena Quispe - CI: 7845123 CB'),
(2, 1, DATE_SUB(NOW(), INTERVAL 22 DAY), 'entregado', 680.00, 25.00, 705.00, 'DEPOSITO_ENVIO', 'Envío interdepartamental La Paz - Comprobante #9981'),
(3, 2, DATE_SUB(NOW(), INTERVAL 35 DAY), 'entregado', 340.00, 10.00, 350.00, 'PUNTO_FIJO', 'Plaza Colón - Sábado 15:00'),
(4, 2, DATE_SUB(NOW(), INTERVAL 12 DAY), 'entregado', 195.00, 0.00, 195.00, 'RECOJO_TIENDA', 'Retira: Carlos Condori - CI: 6598741 LP'),
(5, 3, DATE_SUB(NOW(), INTERVAL 28 DAY), 'entregado', 585.00, 15.00, 600.00, 'DEPOSITO_ENVIO', 'Delivery Zona Norte Cochabamba'),
(6, 3, DATE_SUB(NOW(), INTERVAL 8 DAY), 'entregado', 520.00, 0.00, 520.00, 'RECOJO_TIENDA', 'Retira: Valeria Torrico - CI: 8451290 CB'),
(7, 4, DATE_SUB(NOW(), INTERVAL 18 DAY), 'enviado', 290.00, 15.00, 305.00, 'PUNTO_FIJO', 'El Prado Esq. Reza - Viernes 17:30'),
(8, 5, DATE_SUB(NOW(), INTERVAL 4 DAY), 'preparacion', 240.00, 0.00, 240.00, 'RECOJO_TIENDA', 'Retira: Andrea Vargas - CI: 9123456 CB'),
(9, 6, DATE_SUB(NOW(), INTERVAL 1 DAY), 'confirmado', 310.00, 20.00, 330.00, 'DEPOSITO_ENVIO', 'Envío Oruro Terminal');

INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario) VALUES
(1, 2, 3, 135.00),
(2, 3, 4, 170.00),
(3, 3, 2, 170.00),
(4, 9, 1, 195.00),
(5, 9, 3, 195.00),
(6, 1, 8, 65.00),
(7, 6, 2, 145.00),
(8, 5, 2, 120.00),
(9, 7, 2, 98.00),
(9, 10, 1, 114.00);

INSERT INTO pagos_tienda (pedido_id, numero_transaccion, metodo_pago, monto_pagado, fecha_pago) VALUES
(1, 'TRX-2026-0001', 'QR Simple', 405.00, DATE_SUB(NOW(), INTERVAL 40 DAY)),
(2, 'TRX-2026-0002', 'Transferencia Bancaria', 705.00, DATE_SUB(NOW(), INTERVAL 22 DAY)),
(3, 'TRX-2026-0003', 'QR Simple', 350.00, DATE_SUB(NOW(), INTERVAL 35 DAY)),
(4, 'TRX-2026-0004', 'Efectivo en Tienda', 195.00, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(5, 'TRX-2026-0005', 'Transferencia Bancaria', 600.00, DATE_SUB(NOW(), INTERVAL 28 DAY)),
(6, 'TRX-2026-0006', 'QR Simple', 520.00, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(7, 'TRX-2026-0007', 'QR Simple', 305.00, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(8, 'TRX-2026-0008', 'QR Simple', 240.00, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(9, 'TRX-2026-0009', 'Transferencia Bancaria', 330.00, DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, fecha_movimiento, usuario_id) VALUES
(2, 'salida', 3, 'Venta Tienda Virtual - Pedido #1', DATE_SUB(NOW(), INTERVAL 40 DAY), 4),
(3, 'salida', 4, 'Venta Tienda Virtual - Pedido #2', DATE_SUB(NOW(), INTERVAL 22 DAY), 4),
(3, 'salida', 2, 'Venta Tienda Virtual - Pedido #3', DATE_SUB(NOW(), INTERVAL 35 DAY), 4),
(9, 'salida', 1, 'Venta Tienda Virtual - Pedido #4', DATE_SUB(NOW(), INTERVAL 12 DAY), 4),
(9, 'salida', 3, 'Venta Tienda Virtual - Pedido #5', DATE_SUB(NOW(), INTERVAL 28 DAY), 4),
(1, 'salida', 8, 'Venta Tienda Virtual - Pedido #6', DATE_SUB(NOW(), INTERVAL 8 DAY), 4),
(6, 'salida', 2, 'Venta Tienda Virtual - Pedido #7', DATE_SUB(NOW(), INTERVAL 18 DAY), 4),
(5, 'salida', 2, 'Venta Tienda Virtual - Pedido #8', DATE_SUB(NOW(), INTERVAL 4 DAY), 4),
(7, 'salida', 2, 'Venta Tienda Virtual - Pedido #9', DATE_SUB(NOW(), INTERVAL 1 DAY), 4);

INSERT INTO reclamos (pedido_id, cliente_id, descripcion, estado, fecha_reclamo) VALUES
(3, 2, 'Solicita cambio de talla M a talla L en chamarra', 'RESUELTO', DATE_SUB(NOW(), INTERVAL 33 DAY)),
(7, 4, 'Consulta por horario exacto de entrega en punto fijo', 'ABIERTO', DATE_SUB(NOW(), INTERVAL 17 DAY));

INSERT INTO promociones (nombre, alcance, tipo_promocion, valor, producto_id, categoria_id, monto_minimo, fecha_inicio, fecha_fin, activa, prioridad, tipo_vigencia, live_id) VALUES
('Descuento Temporada Jeans 15%', 'CATEGORIA', 'PORCENTUAL', 15.00, NULL, 2, NULL, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 1, 2, 'FECHAS', NULL),
('Oferta Especial Live Nocturno Bs. 20', 'GLOBAL', 'FIJO', 20.00, NULL, NULL, 150.00, NULL, NULL, 1, 1, 'LIVE', 5),
('2x1 Poleras Básicas', 'PRODUCTO', '2X1', 0.00, 1, NULL, NULL, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 1, 3, 'FECHAS', NULL);

INSERT INTO cupones (codigo, tipo_descuento, valor_descuento, usos_maximos, usos_por_cliente, monto_minimo, estado) VALUES
('BIENVENIDO10', 'PORCENTUAL', 10.00, 100, 1, 100.00, 'ACTIVO'),
('MODA2026', 'FIJO', 25.00, 50, 2, 200.00, 'ACTIVO'),
('VIP50', 'FIJO', 50.00, 30, 1, 400.00, 'ACTIVO');

UPDATE clientes c
LEFT JOIN (
    SELECT cliente_id, COUNT(*) AS cant_pedidos, COALESCE(SUM(total), 0) AS monto_total
    FROM pedidos WHERE estado != 'cancelado' GROUP BY cliente_id
) p ON c.id = p.cliente_id
SET c.clasificacion = CASE
    WHEN COALESCE(p.monto_total, 0) >= 1000 OR COALESCE(p.cant_pedidos, 0) >= 5 THEN 'VIP'
    WHEN COALESCE(p.monto_total, 0) >= 300 OR COALESCE(p.cant_pedidos, 0) >= 2 THEN 'frecuente'
    ELSE 'ocasional'
END;
