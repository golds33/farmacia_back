package com.farmacia.inventario.controller;

import com.farmacia.inventario.model.TransaccionInventario;
import com.farmacia.inventario.payload.request.PeticionTransaccion;
import com.farmacia.inventario.payload.response.RespuestaMensaje;
import com.farmacia.inventario.repository.TransaccionInventarioRepository;
import com.farmacia.inventario.service.ServicioInventario;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/inventario")
public class ControladorInventario {

    @Autowired
    private ServicioInventario servicioInventario;

    @Autowired
    private TransaccionInventarioRepository transaccionRepository;

    @PostMapping("/transaccion")
    @PreAuthorize("hasAuthority('ROL_USUARIO') or hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public ResponseEntity<?> procesarTransaccion(@Valid @RequestBody PeticionTransaccion peticion) {
        try {
            TransaccionInventario transaccion = servicioInventario.procesarTransaccion(peticion);
            return ResponseEntity.ok(transaccion);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new RespuestaMensaje(e.getMessage()));
        }
    }

    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public ResponseEntity<List<TransaccionInventario>> obtenerTransaccionesPorProducto(@PathVariable Long productoId) {
        List<TransaccionInventario> transacciones = transaccionRepository.findByProductoId(productoId);
        return ResponseEntity.ok(transacciones);
    }
}
