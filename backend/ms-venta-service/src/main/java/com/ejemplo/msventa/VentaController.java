package com.ejemplo.msventa;

import feign.FeignException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/venta")
public class VentaController {
    private final MongoTemplate mongo;
    private final Catalogo catalogo;
    private final Inventario inventario;
    private final Caja caja;

    public VentaController(MongoTemplate mongo, Catalogo catalogo, Inventario inventario, Caja caja) {
        this.mongo = mongo;
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.caja = caja;
    }

    @GetMapping
    public List<Venta> listar() {
        return mongo.find(new Query().with(Sort.by(Sort.Direction.DESC, "creadoEn")), Venta.class);
    }

    @GetMapping("/{referencia}")
    public Venta buscar(@PathVariable String referencia) {
        Venta venta = mongo.findById(referencia, Venta.class);
        if (venta == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Venta no encontrada");
        }
        return venta;
    }

    @PostMapping
    public Venta registrar(@Valid @RequestBody Solicitud solicitud) {
        String ref = solicitud.referencia();
        Venta venta = mongo.findById(ref, Venta.class);
        if (venta == null) {
            Producto producto = remoto(() -> catalogo.producto(solicitud.productoId()), "Catálogo");
            BigDecimal total = producto.precio().multiply(BigDecimal.valueOf(solicitud.cantidad()));
            try {
                venta = mongo.insert(new Venta(ref, producto.id(), producto.nombre(), solicitud.cantidad(),
                        producto.precio(), total, Estado.PENDIENTE, Instant.now()));
            } catch (DuplicateKeyException repetido) {
                venta = buscar(ref);
            }
        }
        if (venta.productoId() != solicitud.productoId().intValue()
                || venta.cantidad() != solicitud.cantidad().intValue()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La referencia ya corresponde a otra venta");
        }
        if (venta.estado() == Estado.CONFIRMADA) {
            return venta;
        }

        String refMovimiento = "VENTA-" + ref;
        MovimientoStock salida = new MovimientoStock(refMovimiento, venta.productoId(), -venta.cantidad());
        MovimientoCaja ingreso = new MovimientoCaja(refMovimiento, "INGRESO", venta.total(), "Venta " + ref);
        remoto(() -> inventario.mover(salida), "Inventario");
        remoto(() -> caja.registrar(ingreso), "Caja");
        mongo.updateFirst(Query.query(Criteria.where("_id").is(ref)), new Update().set("estado", Estado.CONFIRMADA),
                Venta.class);
        return buscar(ref);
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
            @NotNull @Positive Integer productoId, @NotNull @Min(1) @Max(100000) Integer cantidad) {}
    public enum Estado { PENDIENTE, CONFIRMADA }

    @Document(collection = "ventas")
    public record Venta(@MongoId(FieldType.STRING) String referencia, int productoId, String producto, int cantidad,
            @Field(targetType = FieldType.DECIMAL128) BigDecimal precioUnitario,
            @Field(targetType = FieldType.DECIMAL128) BigDecimal total, Estado estado, Instant creadoEn) {}
    public record Producto(int id, String nombre, BigDecimal precio) {}
    public record MovimientoStock(String referencia, int productoId, int delta) {}
    public record MovimientoCaja(String referencia, String tipo, BigDecimal importe, String concepto) {}
    public record Stock(int productoId, int stock) {}
    public record EntradaCaja(String referencia) {}

    @FeignClient(name = "ms-catalogo-service")
    public interface Catalogo {
        @GetMapping("/producto/{id}")
        Producto producto(@PathVariable("id") int id);
    }

    @FeignClient(name = "ms-inventario-service")
    public interface Inventario {
        @PostMapping("/inventario/movimientos")
        Stock mover(@RequestBody MovimientoStock movimiento);
    }

    @FeignClient(name = "ms-caja-service")
    public interface Caja {
        @PostMapping("/caja/movimientos")
        EntradaCaja registrar(@RequestBody MovimientoCaja movimiento);
    }
}
