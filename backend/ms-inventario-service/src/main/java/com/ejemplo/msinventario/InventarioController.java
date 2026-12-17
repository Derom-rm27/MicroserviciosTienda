package com.ejemplo.msinventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/inventario")
public class InventarioController {
    private final JdbcClient db;

    public InventarioController(JdbcClient db) {
        this.db = db;
    }

    @GetMapping
    public List<Existencia> listar() {
        return db.sql("SELECT producto_id, stock FROM existencia ORDER BY producto_id")
                .query(Existencia.class).list();
    }

    @GetMapping("/{productoId}")
    public Existencia buscar(@PathVariable Integer productoId) {
        return db.sql("SELECT producto_id, stock FROM existencia WHERE producto_id = :id")
                .param("id", productoId).query(Existencia.class).optional()
                .orElse(new Existencia(productoId, 0));
    }

    @PostMapping("/movimientos")
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Existencia mover(@Valid @RequestBody Solicitud solicitud) {
        if (solicitud.delta() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El movimiento debe modificar el stock");
        }
        db.sql("""
                INSERT INTO existencia (producto_id, stock) VALUES (:id, 0)
                ON DUPLICATE KEY UPDATE stock = existencia.stock
                """).param("id", solicitud.productoId()).update();
        int stock = db.sql("SELECT stock FROM existencia WHERE producto_id = :id FOR UPDATE")
                .param("id", solicitud.productoId()).query(Integer.class).single();
        var previo = db.sql("SELECT producto_id, delta FROM movimiento_inventario WHERE referencia = :ref")
                .param("ref", solicitud.referencia()).query(Movimiento.class).optional();
        if (previo.isPresent()) {
            Movimiento movimiento = previo.get();
            if (movimiento.productoId() != solicitud.productoId().intValue()
                    || movimiento.delta() != solicitud.delta().intValue()) {
                throw conflicto();
            }
            return new Existencia(solicitud.productoId(), stock);
        }
        long saldo = (long) stock + solicitud.delta();
        if (saldo < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente");
        }
        if (saldo > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock supera el límite");
        }
        try {
            db.sql("""
                    INSERT INTO movimiento_inventario (referencia, producto_id, delta) VALUES (:ref, :id, :delta)
                    """).param("ref", solicitud.referencia()).param("id", solicitud.productoId())
                    .param("delta", solicitud.delta()).update();
        } catch (DuplicateKeyException error) {
            throw conflicto();
        }
        db.sql("UPDATE existencia SET stock = :stock WHERE producto_id = :id")
                .param("stock", (int) saldo).param("id", solicitud.productoId()).update();
        return new Existencia(solicitud.productoId(), (int) saldo);
    }

    private ResponseStatusException conflicto() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "La referencia ya tiene otro movimiento");
    }

    public record Solicitud(@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,100}") String referencia,
            @NotNull @Positive Integer productoId, @NotNull Integer delta) {}
    public record Existencia(int productoId, int stock) {}
    private record Movimiento(int productoId, int delta) {}
}
