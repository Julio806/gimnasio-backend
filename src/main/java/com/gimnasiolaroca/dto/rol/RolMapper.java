package com.gimnasiolaroca.dto.rol;

import com.gimnasiolaroca.entity.Rol;

public class RolMapper {

    // Convertir entidad a DTO
    public static RolResponseDTO toResponseDTO(Rol rol) {

        RolResponseDTO dto = new RolResponseDTO();

        dto.setId(rol.getId());
        dto.setNombre(rol.getNombre());

        return dto;
    }

    // Convertir DTO a entidad
    public static Rol toEntity(RolRequestDTO dto) {

        Rol rol = new Rol();

        rol.setNombre(dto.getNombre());

        return rol;
    }
}
