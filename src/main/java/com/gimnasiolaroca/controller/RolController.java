
package com.gimnasiolaroca.controller;

import com.gimnasiolaroca.dto.rol.RolMapper;
import com.gimnasiolaroca.dto.rol.RolRequestDTO;
import com.gimnasiolaroca.dto.rol.RolResponseDTO;

import com.gimnasiolaroca.entity.Rol;
import com.gimnasiolaroca.service.RolService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasRole('ADMIN')")
public class RolController {

    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    // Registrar un nuevo rol
    @PostMapping
    public ResponseEntity<RolResponseDTO> guardar(
            @RequestBody RolRequestDTO dto) {

        Rol rol = RolMapper.toEntity(dto);

        Rol guardado = rolService.guardar(rol);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(RolMapper.toResponseDTO(guardado));
    }

    // Consultar todos los roles
    @GetMapping
    public ResponseEntity<List<RolResponseDTO>> obtenerTodos() {

        List<RolResponseDTO> roles =
                rolService.obtenerTodos()
                        .stream()
                        .map(RolMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(roles);
    }

    // Consultar rol por ID
    @GetMapping("/{id}")
    public ResponseEntity<RolResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        Rol rol = rolService.obtenerPorId(id);

        return ResponseEntity.ok(
                RolMapper.toResponseDTO(rol)
        );
    }

    // Actualizar rol
    @PutMapping("/{id}")
    public ResponseEntity<RolResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody RolRequestDTO dto) {

        Rol datos = RolMapper.toEntity(dto);

        Rol actualizado = rolService.actualizar(id, datos);

        return ResponseEntity.ok(
                RolMapper.toResponseDTO(actualizado)
        );
    }

    // Eliminar rol
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        rolService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
