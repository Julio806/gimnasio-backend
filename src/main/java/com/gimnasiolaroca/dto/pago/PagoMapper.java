package com.gimnasiolaroca.dto.pago;

import com.gimnasiolaroca.entity.Pago;

public class PagoMapper {

    public static PagoResponseDTO toResponseDTO(Pago pago) {

        PagoResponseDTO dto = new PagoResponseDTO();

        dto.setId(pago.getId());
        dto.setTipoPago(pago.getTipoPago());
        dto.setMonto(pago.getMonto());
        dto.setFechaPago(pago.getFechaPago());

        if (pago.getCliente() != null) {
            dto.setClienteId(pago.getCliente().getId());
            dto.setNombreCliente(pago.getCliente().getNombre());
            dto.setApellidosCliente(pago.getCliente().getApellidos());
        }

        if (pago.getMembresia() != null) {
            dto.setMembresiaId(pago.getMembresia().getId());
        }

        return dto;
    }
}
