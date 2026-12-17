package com.ejemplo.mscaja;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/caja")
public class CajaController {
    private final JdbcClient db;

    public CajaController(JdbcClient db) {
        this.db = db;
    }

    @GetMapping("/movimientos")
    public List<Movimiento> movimientos() {
        return db.sql("SELECT * FROM movimiento_caja ORDER BY creado_en DESC, referencia")
                .query(Movimiento.class).list();
    }

    @GetMapping("/saldo")
    public Saldo saldo() {
        BigDecimal total = db.sql("""
                SELECT COALESCE(SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE -importe END), 0)
                FROM movimiento_caja
                """).query(BigDecimal.class).single();
        return new Saldo(total);
    }

    @PostMapping("/movimientos")
    @Transactional
    public Movimiento registrar(@Valid @RequestBody Solicitud solicitud) {
        String concepto = solicitud.concepto().strip();
        db.sql("""
                INSERT INTO movimiento_caja (referencia, tipo, importe, concepto)
                VALUES (:ref, :tipo, :importe, :concepto) ON CONFLICT (referencia) DO NOTHING
                """).param("ref", solicitud.referencia()).param("tipo", solicitud.tipo().name())
                .param("importe", solicitud.importe()).param("concepto", concepto).update();
        Movimiento movimiento = db.sql("SELECT * FROM movimiento_caja WHERE referencia = :ref")
                .param("ref", solicitud.referencia()).query(Movimiento.class).single();
        if (movimiento.tipo() != solicitud.tipo() || movimiento.importe().compareTo(solicitud.importe()) != 0
                || !movimiento.concepto().equals(concepto)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La referencia ya tiene otro movimiento");
        }
        return movimiento;
    }

    public enum Tipo { INGRESO, EGRESO }
    public record Solicitud(@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,100}") String referencia,
            @NotNull Tipo tipo, @NotNull @PositiveOrZero @Digits(integer = 16, fraction = 2) BigDecimal importe,
            @NotBlank @Size(max = 150) String concepto) {}
    public record Movimiento(String referencia, Tipo tipo, BigDecimal importe, String concepto,
            LocalDateTime creadoEn) {}
    public record Saldo(BigDecimal saldo) {}
}
