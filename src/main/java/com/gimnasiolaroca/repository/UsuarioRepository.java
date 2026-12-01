
package com.gimnasiolaroca.repository;

import com.gimnasiolaroca.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    // Contar administradores activos de un rol determinado
    long countByRol_IdAndActivoTrue(Long rolId);
}
