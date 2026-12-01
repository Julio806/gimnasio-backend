
package com.gimnasiolaroca.service;

import com.gimnasiolaroca.entity.Cliente;
import com.gimnasiolaroca.entity.Membresia;
import com.gimnasiolaroca.entity.Pago;
import com.gimnasiolaroca.enums.EstadoMembresia;
import com.gimnasiolaroca.enums.TipoPago;
import com.gimnasiolaroca.repository.ClienteRepository;
import com.gimnasiolaroca.repository.MembresiaRepository;
import com.gimnasiolaroca.repository.PagoRepository;
import com.gimnasiolaroca.dto.pago.PagoMapper;
import com.gimnasiolaroca.dto.pago.PagoResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;
    private final MembresiaRepository membresiaRepository;

    private static final BigDecimal PRECIO_DIARIO =
            new BigDecimal("80.00");

    public PagoService(
            PagoRepository pagoRepository,
            ClienteRepository clienteRepository,
            MembresiaRepository membresiaRepository) {

        this.pagoRepository = pagoRepository;
        this.clienteRepository = clienteRepository;
        this.membresiaRepository = membresiaRepository;
    }

    // Registrar pago de membresía mensual

    public PagoResponseDTO registrarPagoMembresia(
            Long membresiaId, TipoPago tipoPago) {

        if (tipoPago != TipoPago.MEMBRESIA_MENSUAL) {
            throw new RuntimeException(
                    "El tipo de pago debe ser MEMBRESIA_MENSUAL");
        }

        Membresia membresia = membresiaRepository.findById(membresiaId)
                .orElseThrow(() ->
                        new RuntimeException("Membresía no encontrada"));

        if (membresia.getEstado() != EstadoMembresia.PENDIENTE_PAGO) {
            throw new RuntimeException(
                    "La membresía no está pendiente de pago");
        }

        if (pagoRepository.existsByMembresia_Id(membresiaId)) {
            throw new RuntimeException(
                    "Esta membresía ya tiene un pago registrado");
        }

        LocalDateTime fechaHoraPago = LocalDateTime.now();
        LocalDate fechaPago = fechaHoraPago.toLocalDate();

        Pago pago = new Pago();

        pago.setCliente(membresia.getCliente());
        pago.setMembresia(membresia);
        pago.setTipoPago(tipoPago);
        pago.setMonto(membresia.getPrecio());
        pago.setFechaPago(fechaHoraPago);

        Pago pagoGuardado = pagoRepository.save(pago);

        membresia.setFechaInicio(fechaPago);
        membresia.setFechaVencimiento(fechaPago.plusMonths(1));
        membresia.setEstado(EstadoMembresia.ACTIVA);

        membresiaRepository.save(membresia);

        // Convertir a DTO antes de cerrar la transacción.
        return PagoMapper.toResponseDTO(pagoGuardado);
    }


    // Registrar pago de acceso diario
    public Pago registrarPagoDiario(
            Long clienteId, TipoPago tipoPago) {

        if (tipoPago != TipoPago.ACCESO_DIARIO) {
            throw new RuntimeException(
                    "El tipo de pago debe ser ACCESO_DIARIO");
        }

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado"));

        if (!Boolean.TRUE.equals(cliente.getActivo())) {
            throw new RuntimeException("El cliente está inactivo");
        }

        Pago pago = new Pago();

        pago.setCliente(cliente);
        pago.setTipoPago(tipoPago);
        pago.setMonto(PRECIO_DIARIO);
        pago.setFechaPago(LocalDateTime.now());

        return pagoRepository.save(pago);
    }

    @Transactional(readOnly = true)
    public List<Pago> obtenerTodos() {
        return pagoRepository.findAllWithCliente();
    }

    @Transactional(readOnly = true)
    public List<Pago> obtenerPorCliente(Long clienteId) {
        return pagoRepository.findByClienteIdOrderByFechaPagoDesc(clienteId);
    }

    @Transactional(readOnly = true)
    public Pago obtenerPorId(Long id) {
        return pagoRepository.findWithClienteById(id)
                .orElseThrow(() ->
                        new RuntimeException("Pago no encontrado"));
    }
}
