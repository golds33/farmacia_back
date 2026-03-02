package com.farmacia.inventario.service;

import com.farmacia.inventario.model.TransaccionInventario;
import com.farmacia.inventario.model.Producto;
import com.farmacia.inventario.model.TipoTransaccion;
import com.farmacia.inventario.payload.request.PeticionTransaccion;
import com.farmacia.inventario.repository.TransaccionInventarioRepository;
import com.farmacia.inventario.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioInventario {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private TransaccionInventarioRepository transaccionRepository;

    @Transactional
    public TransaccionInventario procesarTransaccion(PeticionTransaccion peticion) {
        Producto producto = productoRepository.findById(peticion.getProductoId())
                .orElseThrow(() -> new RuntimeException("Error: Producto no encontrado"));

        if (peticion.getTipo() == TipoTransaccion.SALIDA && producto.getStock() < peticion.getCantidad()) {
            throw new RuntimeException("Error: No hay stock suficiente para salida/venta");
        }

        TransaccionInventario transaccion = new TransaccionInventario();
        transaccion.setProducto(producto);
        transaccion.setJustificacion(peticion.getJustificacion());
        transaccion.setTipo(peticion.getTipo());

        if (peticion.getTipo() == TipoTransaccion.ENTRADA) {
            transaccion.setCantidad(peticion.getCantidad());
            producto.setStock(producto.getStock() + peticion.getCantidad());
        } else if (peticion.getTipo() == TipoTransaccion.SALIDA) {
            transaccion.setCantidad(-peticion.getCantidad());
            producto.setStock(producto.getStock() - peticion.getCantidad());
        } else { // AJUSTE
            transaccion.setCantidad(peticion.getCantidad());
            producto.setStock(producto.getStock() + peticion.getCantidad());
        }

        productoRepository.save(producto);
        return transaccionRepository.save(transaccion);
    }
}
