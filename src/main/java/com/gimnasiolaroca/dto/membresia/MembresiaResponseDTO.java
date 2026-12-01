
package com.gimnasiolaroca.dto.membresia;

import com.gimnasiolaroca.enums.EstadoMembresia;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MembresiaResponseDTO {

    private Long id;

    private LocalDate fechaInicio;

    private LocalDate fechaVencimiento;

    private BigDecimal precio;

    private EstadoMembresia estado;

    private Long clienteId;

    private String nombreCliente;

    private String apellidosCliente;
}
