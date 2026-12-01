
package com.gimnasiolaroca.repository;

import com.gimnasiolaroca.entity.Membresia;
import com.gimnasiolaroca.enums.EstadoMembresia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MembresiaRepository extends JpaRepository<Membresia, Long> {

    // ==========================================
    // CONSULTAS GENERALES
    // ==========================================

    @EntityGraph(attributePaths = {"cliente"})
    @Query("SELECT m FROM Membresia m")
    List<Membresia> findAllWithCliente();

    @EntityGraph(attributePaths = {"cliente"})
    @Query("SELECT m FROM Membresia m WHERE m.id = :id")
    Optional<Membresia> findWithClienteById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"cliente"})
    List<Membresia> findByClienteIdOrderByFechaInicioDesc(Long clienteId);

    List<Membresia> findByEstado(EstadoMembresia estado);

    List<Membresia> findTop5ByOrderByIdDesc();

    // ==========================================
    // MEMBRESÍAS POR CLIENTE Y ESTADO
    // ==========================================

    Optional<Membresia> findFirstByClienteIdAndEstadoOrderByFechaVencimientoDesc(
            Long clienteId,
            EstadoMembresia estado
    );

    Optional<Membresia> findFirstByClienteIdAndEstadoOrderByIdDesc(
            Long clienteId,
            EstadoMembresia estado
    );

    boolean existsByClienteIdAndEstado(
            Long clienteId,
            EstadoMembresia estado
    );

    long countByEstado(EstadoMembresia estado);

    // ==========================================
    // MEMBRESÍAS POR VENCIMIENTO
    // ==========================================

    List<Membresia> findByEstadoAndFechaVencimientoBetween(
            EstadoMembresia estado,
            LocalDate inicio,
            LocalDate fin
    );

    List<Membresia> findByEstadoAndFechaVencimientoBetweenOrderByFechaVencimientoAsc(
            EstadoMembresia estado,
            LocalDate inicio,
            LocalDate fin
    );

    long countByEstadoAndFechaVencimientoGreaterThanEqual(
            EstadoMembresia estado,
            LocalDate fecha
    );

    // ==========================================
    // DASHBOARD: MEMBRESÍAS ACTIVAS
    // QUE NO ESTÁN PRÓXIMAS A VENCER
    // ==========================================

    @Query("""
        SELECT COUNT(m)
        FROM Membresia m
        WHERE m.estado = :estado
          AND m.fechaVencimiento > :limite
    """)
    long contarMembresiasActivasFueraDePeriodo(
            @Param("estado") EstadoMembresia estado,
            @Param("limite") LocalDate limite
    );

    // ==========================================
    // DASHBOARD: MEMBRESÍAS POR VENCER
    // ==========================================

    @Query("""
        SELECT COUNT(m)
        FROM Membresia m
        WHERE m.estado = :estado
          AND m.fechaVencimiento BETWEEN :hoy AND :limite
    """)
    long contarMembresiasPorVencer(
            @Param("estado") EstadoMembresia estado,
            @Param("hoy") LocalDate hoy,
            @Param("limite") LocalDate limite
    );

    // ==========================================
    // DASHBOARD: MEMBRESÍAS VENCIDAS
    // Incluye registros cuyo estado todavía
    // aparece como ACTIVA pero ya vencieron.
    // ==========================================

    @Query("""
        SELECT COUNT(m)
        FROM Membresia m
        WHERE m.estado = :vencida
           OR (
                m.estado = :activa
                AND m.fechaVencimiento < :hoy
           )
    """)
    long contarMembresiasVencidas(
            @Param("vencida") EstadoMembresia vencida,
            @Param("activa") EstadoMembresia activa,
            @Param("hoy") LocalDate hoy
    );

}
