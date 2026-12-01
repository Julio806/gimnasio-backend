package com.gimnasiolaroca.dto.cliente;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteRequestDTO {

    private String nombre;

    private String apellidos;

    private String telefono;

    private String correo;
}
