
package com.gimnasiolaroca.controller;

import com.gimnasiolaroca.dto.cliente.ClienteMapper;
import com.gimnasiolaroca.dto.cliente.ClienteRequestDTO;
import com.gimnasiolaroca.dto.cliente.ClienteResponseDTO;

import com.gimnasiolaroca.entity.Cliente;
import com.gimnasiolaroca.service.ClienteService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Registrar cliente
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> registrar(
            @RequestBody ClienteRequestDTO dto) {

        Cliente cliente = ClienteMapper.toEntity(dto);

        Cliente guardado = clienteService.guardar(cliente);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ClienteMapper.toResponseDTO(guardado));
    }

    // Consultar todos los clientes
    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> obtenerTodos() {

        List<ClienteResponseDTO> clientes =
                clienteService.obtenerTodos()
                        .stream()
                        .map(ClienteMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(clientes);
    }

    // Consultar clientes activos
    @GetMapping("/activos")
    public ResponseEntity<List<ClienteResponseDTO>> obtenerActivos() {

        List<ClienteResponseDTO> clientes =
                clienteService.obtenerActivos()
                        .stream()
                        .map(ClienteMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(clientes);
    }

    // Consultar cliente por ID
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        Cliente cliente = clienteService.obtenerPorId(id);

        return ResponseEntity.ok(
                ClienteMapper.toResponseDTO(cliente)
        );
    }

    // Actualizar cliente
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody ClienteRequestDTO dto) {

        Cliente datos = ClienteMapper.toEntity(dto);

        Cliente actualizado =
                clienteService.actualizar(id, datos);

        return ResponseEntity.ok(
                ClienteMapper.toResponseDTO(actualizado)
        );
    }

    // Desactivar cliente
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ClienteResponseDTO> desactivar(
            @PathVariable Long id) {

        Cliente cliente = clienteService.desactivar(id);

        return ResponseEntity.ok(
                ClienteMapper.toResponseDTO(cliente)
        );
    }

    // Activar cliente
    @PatchMapping("/{id}/activar")
    public ResponseEntity<ClienteResponseDTO> activar(
            @PathVariable Long id) {

        Cliente cliente = clienteService.activar(id);

        return ResponseEntity.ok(
                ClienteMapper.toResponseDTO(cliente)
        );
    }
}
