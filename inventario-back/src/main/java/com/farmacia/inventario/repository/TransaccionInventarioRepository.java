package com.farmacia.inventario.repository;

import com.farmacia.inventario.model.TransaccionInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransaccionInventarioRepository extends JpaRepository<TransaccionInventario, Long> {
    List<TransaccionInventario> findByProductoId(Long productoId);
}
