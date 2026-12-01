package com.gimnasiolaroca.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponseDTO {

    private String token;
    private Long usuarioId;
    private String username;
    private String rol;
}
