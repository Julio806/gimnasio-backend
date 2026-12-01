
package com.gimnasiolaroca.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.gimnasiolaroca.dto.dashboard.DashboardResponseDTO;
import com.gimnasiolaroca.dto.membresia.MembresiaDashboardDTO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasiolaroca.entity.Membresia;
import com.gimnasiolaroca.enums.EstadoMembresia;
import com.gimnasiolaroca.repository.ClienteRepository;
import com.gimnasiolaroca.repository.MembresiaRepository;
import com.gimnasiolaroca.repository.PagoRepository;
import com.gimnasiolaroca.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final ClienteRepository clienteRepository;
    private final MembresiaRepository membresiaRepository;
    private final PagoRepository pagoRepository;

    private static final int DIAS_POR_VENCER = 7;

    @Override
    public DashboardResponseDTO obtenerResumen() {

        LocalDate hoy = LocalDate.now();
        LocalDate limiteVencimiento = hoy.plusDays(DIAS_POR_VENCER);

        LocalDateTime inicioMes = hoy
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime inicioMesSiguiente = hoy
                .withDayOfMonth(1)
                .plusMonths(1)
                .atStartOfDay();

        // ==========================================
        // 1. CLIENTES REGISTRADOS
        // ==========================================

        long clientesRegistrados = clienteRepository.count();

        // ==========================================
        // 2. MEMBRESÍAS ACTIVAS
        // Incluye las próximas a vencer.
        // ==========================================

        long membresiasActivas =
                membresiaRepository
                        .countByEstadoAndFechaVencimientoGreaterThanEqual(
                                EstadoMembresia.ACTIVA,
                                hoy
                        );

        // ==========================================
        // 3. INGRESOS DEL MES
        // Incluye mensualidades y accesos diarios.
        // ==========================================

        BigDecimal ingresosMes =
                pagoRepository.sumarIngresosEntreFechas(
                        inicioMes,
                        inicioMesSiguiente
                );

        if (ingresosMes == null) {
            ingresosMes = BigDecimal.ZERO;
        }

        // ==========================================
        // 4. CLASIFICACIÓN PARA EL GRÁFICO
        // ==========================================

        // Activas: vencen después de los próximos 7 días.
        long totalActivas =
                membresiaRepository.contarMembresiasActivasFueraDePeriodo(
                        EstadoMembresia.ACTIVA,
                        limiteVencimiento
                );

        // Por vencer: vencen entre hoy y los próximos 7 días.
        long totalPorVencer =
                membresiaRepository.contarMembresiasPorVencer(
                        EstadoMembresia.ACTIVA,
                        hoy,
                        limiteVencimiento
                );

        // Vencidas: estado VENCIDA o fecha de vencimiento anterior a hoy.
        long totalVencidas =
                membresiaRepository.contarMembresiasVencidas(
                        EstadoMembresia.VENCIDA,
                        EstadoMembresia.ACTIVA,
                        hoy
                );

        // Pendientes: todavía no tienen pago confirmado.
        long totalPendientes =
                membresiaRepository.countByEstado(
                        EstadoMembresia.PENDIENTE_PAGO
                );

        // ==========================================
        // 5. MEMBRESÍAS PRÓXIMAS A VENCER
        // ==========================================

        List<Membresia> porVencer =
                membresiaRepository
                        .findByEstadoAndFechaVencimientoBetweenOrderByFechaVencimientoAsc(
                                EstadoMembresia.ACTIVA,
                                hoy,
                                limiteVencimiento
                        );

        // ==========================================
        // 6. ÚLTIMAS CINCO MEMBRESÍAS
        // ==========================================

        List<Membresia> ultimas =
                membresiaRepository.findTop5ByOrderByIdDesc();

        List<MembresiaDashboardDTO> ultimasDTO =
                ultimas.stream()
                        .map(m -> convertirMembresia(m, hoy))
                        .toList();

        // ==========================================
        // 7. AVISOS DE MEMBRESÍAS
        // ==========================================

        List<MembresiaDashboardDTO> avisosDTO =
                porVencer.stream()
                        .map(m -> convertirMembresia(m, hoy))
                        .toList();

        // ==========================================
        // 8. RESPUESTA DEL DASHBOARD
        // ==========================================

        return new DashboardResponseDTO(
                clientesRegistrados,
                membresiasActivas,
                ingresosMes,
                porVencer.size(),
                totalActivas,
                totalPorVencer,
                totalVencidas,
                totalPendientes,
                ultimasDTO,
                avisosDTO
        );
    }

    // ==========================================
    // CONVERTIR MEMBRESÍA A DTO
    // ==========================================

    private MembresiaDashboardDTO convertirMembresia(
            Membresia membresia,
            LocalDate hoy
    ) {

        String estado = membresia.getEstado().name();

        if (membresia.getFechaVencimiento() != null
                && membresia.getFechaVencimiento().isBefore(hoy)) {

            estado = EstadoMembresia.VENCIDA.name();

        } else if (membresia.getEstado() == EstadoMembresia.ACTIVA
                && membresia.getFechaVencimiento() != null
                && !membresia.getFechaVencimiento()
                .isAfter(hoy.plusDays(DIAS_POR_VENCER))) {

            estado = "POR_VENCER";
        }

        return new MembresiaDashboardDTO(
                membresia.getId(),
                membresia.getCliente().getId(),
                membresia.getCliente().getNombre(),
                membresia.getCliente().getApellidos(),
                membresia.getFechaInicio(),
                membresia.getFechaVencimiento(),
                estado,
                "Mensual"
        );
    }
}
