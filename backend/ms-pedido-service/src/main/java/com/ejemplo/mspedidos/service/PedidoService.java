package com.ejemplo.mspedidos.service;

import com.ejemplo.mspedidos.dto.ClienteReferencia;
import com.ejemplo.mspedidos.dto.PedidoRespuesta;
import com.ejemplo.mspedidos.dto.PedidoSolicitud;
import com.ejemplo.mspedidos.dto.ProductoReferencia;
import com.ejemplo.mspedidos.entity.Pedido;
import com.ejemplo.mspedidos.feign.ClienteFeign;
import com.ejemplo.mspedidos.feign.ProductoFeign;
import com.ejemplo.mspedidos.feign.ReferenciaFallida;
import com.ejemplo.mspedidos.repository.PedidoRepository;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ClienteFeign clientes;
    private final ProductoFeign productos;

    public PedidoService(PedidoRepository pedidos, ClienteFeign clientes, ProductoFeign productos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.productos = productos;
    }

    public List<PedidoRespuesta> listar() {
        return pedidos.findAll(Sort.by("id")).stream().map(this::enriquecer).toList();
    }

    public PedidoRespuesta buscar(Integer id) {
        return enriquecer(buscarPedido(id));
    }

    public PedidoRespuesta crear(PedidoSolicitud solicitud) {
        ClienteReferencia cliente = clientes.buscar(solicitud.clienteId());
        ProductoReferencia producto = productos.buscar(solicitud.productoId());
        Pedido pedido = new Pedido(solicitud.clienteId(), solicitud.productoId(), solicitud.cantidad(),
                producto.precio(), solicitud.estado());
        return respuesta(pedidos.save(pedido), cliente, producto);
    }

    public PedidoRespuesta actualizar(Integer id, PedidoSolicitud solicitud) {
        Pedido pedido = buscarPedido(id);
        ClienteReferencia cliente = clientes.buscar(solicitud.clienteId());
        ProductoReferencia producto = productos.buscar(solicitud.productoId());
        pedido.actualizar(solicitud.clienteId(), solicitud.productoId(), solicitud.cantidad(),
                producto.precio(), solicitud.estado());
        try {
            return respuesta(pedidos.saveAndFlush(pedido), cliente, producto);
        } catch (OptimisticLockingFailureException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pedido cambió. Actualiza la lista.", error);
        }
    }

    public void eliminar(Integer id) {
        try {
            pedidos.delete(buscarPedido(id));
        } catch (OptimisticLockingFailureException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pedido cambió. Actualiza la lista.", error);
        }
    }

    private Pedido buscarPedido(Integer id) {
        return pedidos.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    private PedidoRespuesta enriquecer(Pedido pedido) {
        ClienteReferencia cliente = referenciaOpcional(() -> clientes.buscar(pedido.getClienteId()));
        ProductoReferencia producto = referenciaOpcional(() -> productos.buscar(pedido.getProductoId()));
        return respuesta(pedido, cliente, producto);
    }

    private <T> T referenciaOpcional(Supplier<T> consulta) {
        try {
            return consulta.get();
        } catch (ReferenciaFallida error) {
            return null;
        }
    }

    private PedidoRespuesta respuesta(Pedido pedido, ClienteReferencia cliente, ProductoReferencia producto) {
        return new PedidoRespuesta(pedido.getId(), pedido.getClienteId(), pedido.getProductoId(),
                pedido.getFecha(), pedido.getCantidad(), pedido.getPrecioUnitario(), pedido.getTotal(),
                pedido.getEstado(), cliente, producto);
    }
}
