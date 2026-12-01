package com.gimnasiolaroca.dto.cliente;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteResponseDTO {

    private Long id;

    private String nombre;

    private String apellidos;

    private String telefono;

    private String correo;

    private LocalDate fechaRegistro;

    private Boolean activo;
}
