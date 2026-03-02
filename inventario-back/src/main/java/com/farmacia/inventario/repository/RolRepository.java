package com.farmacia.inventario.repository;

import com.farmacia.inventario.model.ERol;
import com.farmacia.inventario.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {
    Optional<Rol> findByNombre(ERol nombre);
}
