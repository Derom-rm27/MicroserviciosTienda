CREATE TABLE IF NOT EXISTS compra (
    referencia VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    producto_id INT NOT NULL,
    proveedor VARCHAR(100) NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    costo_unitario DECIMAL(12,2) NOT NULL CHECK (costo_unitario > 0),
    total DECIMAL(18,2) NOT NULL,
    estado VARCHAR(15) NOT NULL CHECK (estado IN ('PENDIENTE', 'RECIBIDA')),
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
