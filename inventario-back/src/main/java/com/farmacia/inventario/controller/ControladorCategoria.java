package com.farmacia.inventario.controller;

import com.farmacia.inventario.model.Categoria;
import com.farmacia.inventario.payload.request.PeticionCategoria;
import com.farmacia.inventario.payload.response.RespuestaMensaje;
import com.farmacia.inventario.repository.CategoriaRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/categorias")
public class ControladorCategoria {

    @Autowired
    CategoriaRepository categoriaRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('ROL_USUARIO') or hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public List<Categoria> obtenerCategorias() {
        return categoriaRepository.findAll();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public ResponseEntity<?> crearCategoria(@Valid @RequestBody PeticionCategoria peticion) {
        if (categoriaRepository.existsByNombre(peticion.getNombre())) {
            return ResponseEntity.badRequest().body(new RespuestaMensaje("Error: El nombre de la categoría ya existe"));
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(peticion.getNombre());
        categoria.setDescripcion(peticion.getDescripcion());

        categoriaRepository.save(categoria);
        return ResponseEntity.ok(categoria);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_GERENTE') or hasAuthority('ROL_ADMIN')")
    public ResponseEntity<?> actualizarCategoria(@PathVariable Long id,
            @Valid @RequestBody PeticionCategoria peticion) {
        if (!categoriaRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(new RespuestaMensaje("Error: La categoría no existe"));
        }

        Categoria categoria = categoriaRepository.findById(id).get();

        // Verificar si el nuevo nombre ya lo tiene OTRA categoría distinta
        if (!categoria.getNombre().equals(peticion.getNombre())
                && categoriaRepository.existsByNombre(peticion.getNombre())) {
            return ResponseEntity.badRequest()
                    .body(new RespuestaMensaje("Error: El nombre de la categoría ya está en uso"));
        }

        categoria.setNombre(peticion.getNombre());
        categoria.setDescripcion(peticion.getDescripcion());

        categoriaRepository.save(categoria);
        return ResponseEntity.ok(categoria);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public ResponseEntity<?> eliminarCategoria(@PathVariable Long id) {
        if (!categoriaRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(new RespuestaMensaje("Error: La categoría no existe"));
        }
        categoriaRepository.deleteById(id);
        return ResponseEntity.ok(new RespuestaMensaje("Categoría eliminada con éxito"));
    }
}
