CREATE TABLE IF NOT EXISTS existencia (
    producto_id INT PRIMARY KEY,
    stock INT NOT NULL CHECK (stock >= 0)
);

CREATE TABLE IF NOT EXISTS movimiento_inventario (
    referencia VARCHAR(100) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    producto_id INT NOT NULL,
    delta INT NOT NULL CHECK (delta <> 0),
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (producto_id) REFERENCES existencia(producto_id)
);
