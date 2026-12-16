-- Ejecuta como administrador de MySQL 8.4. Conserva las claves generadas localmente.
CREATE DATABASE IF NOT EXISTS ms_producto CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ms_cliente CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ms_pedido CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'manufactura_producto'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
CREATE USER IF NOT EXISTS 'manufactura_cliente'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
CREATE USER IF NOT EXISTS 'manufactura_pedido'@'localhost' IDENTIFIED BY RANDOM PASSWORD;

-- Los servicios necesitan permisos de DDL para generar sus tablas con Hibernate.
GRANT ALL PRIVILEGES ON ms_producto.* TO 'manufactura_producto'@'localhost';
GRANT ALL PRIVILEGES ON ms_cliente.* TO 'manufactura_cliente'@'localhost';
GRANT ALL PRIVILEGES ON ms_pedido.* TO 'manufactura_pedido'@'localhost';
