
package com.gimnasiolaroca.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

import com.gimnasiolaroca.dto.membresia.MembresiaDashboardDTO;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponseDTO {

    private long clientesRegistrados;

    private long membresiasActivas;

    private BigDecimal ingresosMes;

    private long membresiasPorVencer;

    // Categorías independientes para el gráfico
    private long totalActivas;
    private long totalPorVencer;
    private long totalVencidas;
    private long totalPendientes;

    private List<MembresiaDashboardDTO> ultimasMembresias;

    private List<MembresiaDashboardDTO> avisos;
}
