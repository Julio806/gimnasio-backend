package com.gimnasiolaroca.dto.usuario;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRequestDTO {

    private String username;

    private String password;

    private Long rolId;
}
