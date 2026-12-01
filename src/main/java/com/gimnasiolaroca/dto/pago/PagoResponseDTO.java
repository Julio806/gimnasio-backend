package com.gimnasiolaroca.dto.pago;

import com.gimnasiolaroca.enums.TipoPago;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PagoResponseDTO {

    private Long id;

    private TipoPago tipoPago;

    private BigDecimal monto;

    private LocalDateTime fechaPago;

    private Long clienteId;

    private String nombreCliente;

    private String apellidosCliente;

    private Long membresiaId;
}
