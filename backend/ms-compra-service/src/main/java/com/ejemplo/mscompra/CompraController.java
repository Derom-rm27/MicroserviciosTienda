package com.ejemplo.mscompra;

import feign.FeignException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/compra")
public class CompraController {
    private final JdbcClient db;
    private final Catalogo catalogo;
    private final Inventario inventario;
    private final Caja caja;

    public CompraController(JdbcClient db, Catalogo catalogo, Inventario inventario, Caja caja) {
        this.db = db;
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.caja = caja;
    }

    @GetMapping
    public List<Compra> listar() {
        return db.sql("SELECT * FROM compra ORDER BY creado_en DESC, referencia").query(Compra.class).list();
    }

    @GetMapping("/{referencia}")
    public Compra buscar(@PathVariable String referencia) {
        return encontrar(referencia).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Compra no encontrada"));
    }

    @PostMapping
    public Compra registrar(@Valid @RequestBody Solicitud solicitud) {
        String ref = solicitud.referencia();
        Optional<Compra> previa = encontrar(ref);
        if (previa.isEmpty()) {
            remoto(() -> catalogo.producto(solicitud.productoId()), "Catálogo");
            BigDecimal total = solicitud.costoUnitario().multiply(BigDecimal.valueOf(solicitud.cantidad()));
            db.sql("""
                    INSERT INTO compra (referencia, producto_id, proveedor, cantidad, costo_unitario, total, estado)
                    VALUES (:ref, :id, :proveedor, :cantidad, :costo, :total, 'PENDIENTE')
                    ON DUPLICATE KEY UPDATE referencia = compra.referencia
                    """).param("ref", ref).param("id", solicitud.productoId()).param("proveedor", solicitud.proveedor().strip())
                    .param("cantidad", solicitud.cantidad()).param("costo", solicitud.costoUnitario())
                    .param("total", total).update();
        }
        Compra compra = previa.orElseGet(() -> buscar(ref));
        if (compra.productoId() != solicitud.productoId().intValue()
                || compra.cantidad() != solicitud.cantidad().intValue()
                || compra.costoUnitario().compareTo(solicitud.costoUnitario()) != 0
                || !compra.proveedor().equals(solicitud.proveedor().strip())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La referencia ya corresponde a otra compra");
        }
        if (compra.estado() == Estado.RECIBIDA) {
            return compra;
        }

        String movimiento = "COMPRA-" + ref;
        remoto(() -> { inventario.mover(new MovimientoStock(movimiento, compra.productoId(), compra.cantidad())); return null; }, "Inventario");
        remoto(() -> { caja.registrar(new MovimientoCaja(movimiento, "EGRESO", compra.total(), "Compra " + ref)); return null; }, "Caja");
        db.sql("UPDATE compra SET estado = 'RECIBIDA' WHERE referencia = :ref")
                .param("ref", ref).update();
        return buscar(ref);
    }

    private Optional<Compra> encontrar(String referencia) {
        return db.sql("SELECT * FROM compra WHERE referencia = :ref")
                .param("ref", referencia).query(Compra.class).optional();
    }

    private static <T> T remoto(Supplier<T> consulta, String servicio) {
        try {
            return consulta.get();
        } catch (RuntimeException error) {
            for (Throwable causa = error; causa != null; causa = causa.getCause()) {
                if (causa instanceof FeignException.NotFound) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Referencia inexistente en " + servicio, error);
                }
                if (causa instanceof FeignException.Conflict) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflicto en " + servicio, error);
                }
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, servicio + " no disponible", error);
        }
    }

    public record Solicitud(@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,64}") String referencia,
            @NotNull @Positive Integer productoId, @NotBlank @Size(max = 100) String proveedor,
            @NotNull @Min(1) @Max(100000) Integer cantidad,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal costoUnitario) {}
    public enum Estado { PENDIENTE, RECIBIDA }
    public record Compra(String referencia, int productoId, String proveedor, int cantidad, BigDecimal costoUnitario,
            BigDecimal total, Estado estado, LocalDateTime creadoEn) {}
    public record Producto(int id) {}
    public record MovimientoStock(String referencia, int productoId, int delta) {}
    public record MovimientoCaja(String referencia, String tipo, BigDecimal importe, String concepto) {}

    @FeignClient(name = "ms-catalogo-service")
    public interface Catalogo {
        @GetMapping("/producto/{id}")
        Producto producto(@PathVariable("id") int id);
    }

    @FeignClient(name = "ms-inventario-service")
    public interface Inventario {
        @PostMapping("/inventario/movimientos")
        void mover(@RequestBody MovimientoStock movimiento);
    }

    @FeignClient(name = "ms-caja-service")
    public interface Caja {
        @PostMapping("/caja/movimientos")
        void registrar(@RequestBody MovimientoCaja movimiento);
    }
}
