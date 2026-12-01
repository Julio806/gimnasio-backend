package com.gimnasiolaroca.repository;

import com.gimnasiolaroca.entity.Pago;
import com.gimnasiolaroca.enums.TipoPago;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByTipoPagoOrderByFechaPagoDesc(TipoPago tipoPago);

    List<Pago> findAllByOrderByFechaPagoDesc();

    long countByTipoPago(TipoPago tipoPago);

    boolean existsByMembresia_Id(Long membresiaId);

    @EntityGraph(attributePaths = {"cliente"})
    @Query("SELECT p FROM Pago p ORDER BY p.fechaPago DESC")
    List<Pago> findAllWithCliente();

    @EntityGraph(attributePaths = {"cliente"})
    @Query("SELECT p FROM Pago p WHERE p.id = :id")
    Optional<Pago> findWithClienteById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"cliente"})
    List<Pago> findByClienteIdOrderByFechaPagoDesc(Long clienteId);

    @Query("""
    SELECT COALESCE(SUM(p.monto), 0)
    FROM Pago p
    WHERE p.fechaPago >= :inicio
      AND p.fechaPago < :fin
""")
    BigDecimal sumarIngresosEntreFechas(
            @Param("inicio") java.time.LocalDateTime inicio,
            @Param("fin") java.time.LocalDateTime fin
    );

}