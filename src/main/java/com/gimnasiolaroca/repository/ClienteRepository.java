package com.gimnasiolaroca.repository;

import com.gimnasiolaroca.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCorreoIgnoreCase(String correo);

    List<Cliente> findByNombreContainingIgnoreCase(String nombre);

    List<Cliente> findByActivo(Boolean activo);

    long countByActivoTrue();


}