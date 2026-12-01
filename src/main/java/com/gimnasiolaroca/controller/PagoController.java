
package com.gimnasiolaroca.controller;

import com.gimnasiolaroca.dto.pago.PagoMapper;
import com.gimnasiolaroca.dto.pago.PagoResponseDTO;

import com.gimnasiolaroca.entity.Pago;
import com.gimnasiolaroca.enums.TipoPago;
import com.gimnasiolaroca.service.PagoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    // Registrar pago de membresía mensual

    @PostMapping("/membresia/{membresiaId}")
    public ResponseEntity<PagoResponseDTO> registrarPagoMembresia(
            @PathVariable Long membresiaId) {

        PagoResponseDTO respuesta = pagoService.registrarPagoMembresia(
                membresiaId,
                TipoPago.MEMBRESIA_MENSUAL
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }


    // Registrar pago de acceso diario
    @PostMapping("/diario/cliente/{clienteId}")
    public ResponseEntity<PagoResponseDTO> registrarPagoDiario(
            @PathVariable Long clienteId) {

        Pago pago = pagoService.registrarPagoDiario(
                clienteId,
                TipoPago.ACCESO_DIARIO
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PagoMapper.toResponseDTO(pago));
    }

    // Consultar todos los pagos
    @GetMapping
    public ResponseEntity<List<PagoResponseDTO>> obtenerTodos() {

        List<PagoResponseDTO> pagos =
                pagoService.obtenerTodos()
                        .stream()
                        .map(PagoMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(pagos);
    }

    // Consultar pagos de un cliente
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PagoResponseDTO>> obtenerPorCliente(
            @PathVariable Long clienteId) {

        List<PagoResponseDTO> pagos =
                pagoService.obtenerPorCliente(clienteId)
                        .stream()
                        .map(PagoMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(pagos);
    }

    // Consultar pago por ID
    @GetMapping("/{id}")
    public ResponseEntity<PagoResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        Pago pago = pagoService.obtenerPorId(id);

        return ResponseEntity.ok(
                PagoMapper.toResponseDTO(pago)
        );
    }

    @GetMapping("/reportes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PagoResponseDTO>> obtenerPagosParaReportes() {

        List<PagoResponseDTO> pagos =
                pagoService.obtenerTodos()
                        .stream()
                        .map(PagoMapper::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(pagos);
    }
}
