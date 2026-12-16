package com.ejemplo.mscliente.service;

import com.ejemplo.mscliente.dto.ClienteSolicitud;
import com.ejemplo.mscliente.entity.Cliente;
import com.ejemplo.mscliente.repository.ClienteRepository;
import java.sql.SQLException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClienteService {

    private final ClienteRepository clientes;

    public ClienteService(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    public List<Cliente> listar() {
        return clientes.findAll(Sort.by("id"));
    }

    public Cliente buscar(Integer id) {
        return clientes.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }

    @Transactional
    public Cliente crear(ClienteSolicitud solicitud) {
        return guardar(new Cliente(solicitud));
    }

    @Transactional
    public Cliente actualizar(Integer id, ClienteSolicitud solicitud) {
        Cliente cliente = buscar(id);
        cliente.actualizar(solicitud);
        return guardar(cliente);
    }

    @Transactional
    public void eliminar(Integer id) {
        clientes.delete(buscar(id));
    }

    private Cliente guardar(Cliente cliente) {
        try {
            return clientes.saveAndFlush(cliente);
        } catch (DataIntegrityViolationException error) {
            if (error.getMostSpecificCause() instanceof SQLException sql && sql.getErrorCode() == 1062) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El DNI ya está registrado", error);
            }
            throw error;
        }
    }
}
