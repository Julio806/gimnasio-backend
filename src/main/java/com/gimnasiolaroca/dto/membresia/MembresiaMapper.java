
package com.gimnasiolaroca.dto.membresia;

import com.gimnasiolaroca.entity.Membresia;

public class MembresiaMapper {

    // Convertir entidad a DTO
    public static MembresiaResponseDTO toResponseDTO(
            Membresia membresia) {

        MembresiaResponseDTO dto = new MembresiaResponseDTO();

        dto.setId(membresia.getId());
        dto.setFechaInicio(membresia.getFechaInicio());
        dto.setFechaVencimiento(membresia.getFechaVencimiento());
        dto.setPrecio(membresia.getPrecio());
        dto.setEstado(membresia.getEstado());

        if (membresia.getCliente() != null) {
            dto.setClienteId(membresia.getCliente().getId());
            dto.setNombreCliente(membresia.getCliente().getNombre());
            dto.setApellidosCliente(membresia.getCliente().getApellidos());
        }

        return dto;
    }
}
