package com.ejemplo.mscliente.entity;

import com.ejemplo.mscliente.dto.ClienteSolicitud;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "cliente", uniqueConstraints = @UniqueConstraint(name = "uk_cliente_dni", columnNames = "dni"))
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 8)
    private String dni;

    @Column(nullable = false, length = 100)
    private String nombres;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(length = 30)
    private String telefono;

    @Column(length = 254)
    private String correo;

    private String direccion;

    protected Cliente() {
    }

    public Cliente(ClienteSolicitud solicitud) {
        actualizar(solicitud);
    }

    public void actualizar(ClienteSolicitud solicitud) {
        dni = solicitud.dni();
        nombres = solicitud.nombres().strip();
        apellidos = solicitud.apellidos().strip();
        telefono = textoOpcional(solicitud.telefono());
        correo = textoOpcional(solicitud.correo());
        direccion = textoOpcional(solicitud.direccion());
    }

    private String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    public Integer getId() {
        return id;
    }

    public String getDni() {
        return dni;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }
}
