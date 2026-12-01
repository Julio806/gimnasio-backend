
package com.gimnasiolaroca.controller;

import com.gimnasiolaroca.dto.membresia.MembresiaMapper;
import com.gimnasiolaroca.dto.membresia.MembresiaResponseDTO;

import com.gimnasiolaroca.entity.Membresia;
import com.gimnasiolaroca.service.MembresiaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membresias")
public class MembresiaController {

    private final MembresiaService membresiaService;

    public MembresiaController(MembresiaService membresiaService) {
        this.membresiaService = membresiaService;
    }

    // Registrar una nueva membresía
    @PostMapping("/cliente/{clienteId}")
    public ResponseEntity<MembresiaResponseDTO> registrar(
            @PathVariable Long clienteId) {

        Membresia membresia = membresiaService.registrar(clienteId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(MembresiaMapper.toResponseDTO(membresia));
    }

    // Obtener todas las membresías
    @GetMapping
    public ResponseEntity<List<MembresiaResponseDTO>> obtenerTodas() {

        List<MembresiaResponseDTO> membresias =
                membresiaService.obtenerTodas()
                        .stream()
                        .map(MembresiaMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(membresias);
    }

    // Obtener una membresía por ID
    @GetMapping("/{id}")
    public ResponseEntity<MembresiaResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        Membresia membresia = membresiaService.obtenerPorId(id);

        return ResponseEntity.ok(
                MembresiaMapper.toResponseDTO(membresia)
        );
    }

    // Obtener membresías de un cliente
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<MembresiaResponseDTO>> obtenerPorCliente(
            @PathVariable Long clienteId) {

        List<MembresiaResponseDTO> membresias =
                membresiaService.obtenerPorCliente(clienteId)
                        .stream()
                        .map(MembresiaMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(membresias);
    }

    // Actualizar vencimientos
    @PutMapping("/actualizar-vencimientos")
    public ResponseEntity<String> actualizarVencimientos() {

        membresiaService.actualizarVencimientos();

        return ResponseEntity.ok(
                "Los vencimientos de las membresías fueron actualizados"
        );
    }
}
