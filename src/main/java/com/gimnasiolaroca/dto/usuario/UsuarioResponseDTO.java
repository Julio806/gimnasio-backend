package com.gimnasiolaroca.dto.usuario;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioResponseDTO {

    private Long id;

    private String username;

    private Boolean activo;

    private Long rolId;

    private String nombreRol;
}
