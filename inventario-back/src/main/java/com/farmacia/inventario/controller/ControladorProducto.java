package com.farmacia.inventario.controller;

import com.farmacia.inventario.model.Categoria;
import com.farmacia.inventario.model.Producto;
import com.farmacia.inventario.payload.request.PeticionProducto;
import com.farmacia.inventario.payload.response.RespuestaMensaje;
import com.farmacia.inventario.repository.CategoriaRepository;
import com.farmacia.inventario.repository.ProductoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/productos")
public class ControladorProducto {

    @Autowired
    ProductoRepository productoRepository;

    @Autowired
    CategoriaRepository categoriaRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('ROL_USUARIO') or hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_USUARIO') or hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return productoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public ResponseEntity<?> crearProducto(@Valid @RequestBody PeticionProducto peticion) {
        if (productoRepository.findByNombre(peticion.getNombre()).isPresent()) {
            return ResponseEntity.badRequest().body(new RespuestaMensaje("Error: El producto ya existe"));
        }

        Categoria categoria = categoriaRepository.findById(peticion.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Error: Categoría no encontrada"));

        Producto producto = new Producto();
        producto.setNombre(peticion.getNombre());
        producto.setDescripcion(peticion.getDescripcion());
        producto.setPrecio(peticion.getPrecio());
        producto.setStock(peticion.getStockInicial());
        producto.setCategoria(categoria);

        productoRepository.save(producto);
        return ResponseEntity.ok(producto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public ResponseEntity<?> actualizarProducto(@PathVariable Long id, @Valid @RequestBody PeticionProducto peticion) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Producto no encontrado"));

        Categoria categoria = categoriaRepository.findById(peticion.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Error: Categoría no encontrada"));

        producto.setNombre(peticion.getNombre());
        producto.setDescripcion(peticion.getDescripcion());
        producto.setPrecio(peticion.getPrecio());
        producto.setCategoria(categoria);

        productoRepository.save(producto);
        return ResponseEntity.ok(producto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Producto no encontrado"));

        productoRepository.delete(producto);
        return ResponseEntity.ok(new RespuestaMensaje("Producto eliminado con éxito"));
    }
}
