
package com.gimnasiolaroca.dto.membresia;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembresiaDashboardDTO {

    private Long id;
    private Long clienteId;
    private String nombreCliente;
    private String apellidosCliente;
    private LocalDate fechaInicio;
    private LocalDate fechaVencimiento;
    private String estado;
    private String tipoMembresia;
}
