
package com.gimnasiolaroca.controller;

import com.gimnasiolaroca.dto.usuario.UsuarioMapper;
import com.gimnasiolaroca.dto.usuario.UsuarioRequestDTO;
import com.gimnasiolaroca.dto.usuario.UsuarioPasswordRequestDTO;
import com.gimnasiolaroca.dto.usuario.UsuarioResponseDTO;

import com.gimnasiolaroca.entity.Usuario;
import com.gimnasiolaroca.service.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Registrar usuario
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> guardar(
            @RequestBody UsuarioRequestDTO dto) {

        Usuario usuario = usuarioService.guardar(
                dto.getUsername(),
                dto.getPassword(),
                dto.getRolId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UsuarioMapper.toResponseDTO(usuario));
    }

    // Consultar todos los usuarios
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> obtenerTodos() {

        List<UsuarioResponseDTO> usuarios =
                usuarioService.obtenerTodos()
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(usuarios);
    }

    // Consultar usuarios activos
    @GetMapping("/activos")
    public ResponseEntity<List<UsuarioResponseDTO>> obtenerActivos() {

        List<UsuarioResponseDTO> usuarios =
                usuarioService.obtenerActivos()
                        .stream()
                        .map(UsuarioMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(usuarios);
    }

    // Consultar usuario por ID
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        Usuario usuario = usuarioService.obtenerPorId(id);

        return ResponseEntity.ok(
                UsuarioMapper.toResponseDTO(usuario)
        );
    }

    // Cambiar contraseña
    @PatchMapping("/{id}/password")
    public ResponseEntity<UsuarioResponseDTO> cambiarPassword(
            @PathVariable Long id,
            @RequestBody UsuarioPasswordRequestDTO dto) {

        Usuario usuario = usuarioService.cambiarPassword(
                id,
                dto.getNuevaPassword()
        );

        return ResponseEntity.ok(
                UsuarioMapper.toResponseDTO(usuario)
        );
    }

    // Cambiar rol
    @PatchMapping("/{id}/rol/{rolId}")
    public ResponseEntity<UsuarioResponseDTO> cambiarRol(
            @PathVariable Long id,
            @PathVariable Long rolId) {

        Usuario usuario = usuarioService.cambiarRol(id, rolId);

        return ResponseEntity.ok(
                UsuarioMapper.toResponseDTO(usuario)
        );
    }

    // Desactivar usuario
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<UsuarioResponseDTO> desactivar(
            @PathVariable Long id) {

        Usuario usuario = usuarioService.desactivar(id);

        return ResponseEntity.ok(
                UsuarioMapper.toResponseDTO(usuario)
        );
    }

    // Activar usuario
    @PatchMapping("/{id}/activar")
    public ResponseEntity<UsuarioResponseDTO> activar(
            @PathVariable Long id) {

        Usuario usuario = usuarioService.activar(id);

        return ResponseEntity.ok(
                UsuarioMapper.toResponseDTO(usuario)
        );
    }
}
