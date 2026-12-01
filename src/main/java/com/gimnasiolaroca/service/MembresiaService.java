
package com.gimnasiolaroca.service;

import com.gimnasiolaroca.entity.Cliente;
import com.gimnasiolaroca.entity.Membresia;
import com.gimnasiolaroca.enums.EstadoMembresia;
import com.gimnasiolaroca.repository.ClienteRepository;
import com.gimnasiolaroca.repository.MembresiaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MembresiaService {

    private final MembresiaRepository membresiaRepository;
    private final ClienteRepository clienteRepository;

    private static final BigDecimal PRECIO_MENSUAL =
            new BigDecimal("400.00");

    public MembresiaService(
            MembresiaRepository membresiaRepository,
            ClienteRepository clienteRepository) {

        this.membresiaRepository = membresiaRepository;
        this.clienteRepository = clienteRepository;
    }

    // Registrar membresía mensual pendiente de pago
// Registrar o recuperar una mensualidad pendiente

    public Membresia registrar(Long clienteId) {

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado"));

        if (!Boolean.TRUE.equals(cliente.getActivo())) {
            throw new RuntimeException(
                    "No se puede registrar una membresía a un cliente inactivo");
        }

        LocalDate hoy = LocalDate.now();

        // 1. Actualizar las membresías vencidas de este cliente.
        List<Membresia> historial =
                membresiaRepository.findByClienteIdOrderByFechaInicioDesc(clienteId);

        for (Membresia existente : historial) {

            if (existente.getEstado() == EstadoMembresia.ACTIVA
                    && existente.getFechaVencimiento() != null
                    && existente.getFechaVencimiento().isBefore(hoy)) {

                existente.setEstado(EstadoMembresia.VENCIDA);
            }
        }

        membresiaRepository.saveAll(historial);

        // 2. Buscar si ya existe una mensualidad pendiente.
        Optional<Membresia> pendiente =
                membresiaRepository
                        .findFirstByClienteIdAndEstadoOrderByIdDesc(
                                clienteId,
                                EstadoMembresia.PENDIENTE_PAGO
                        );

        if (pendiente.isPresent()) {
            return pendiente.get();
        }

        // 3. Comprobar si todavía tiene una membresía vigente.
        boolean tieneActiva =
                membresiaRepository.existsByClienteIdAndEstado(
                        clienteId,
                        EstadoMembresia.ACTIVA
                );

        if (tieneActiva) {
            throw new RuntimeException(
                    "El cliente todavía tiene una membresía vigente");
        }

        // 4. Crear una nueva mensualidad pendiente.
        Membresia membresia = new Membresia();

        membresia.setCliente(cliente);
        membresia.setFechaInicio(null);
        membresia.setFechaVencimiento(null);
        membresia.setPrecio(PRECIO_MENSUAL);
        membresia.setEstado(EstadoMembresia.PENDIENTE_PAGO);

        return membresiaRepository.save(membresia);
    }


    @Transactional(readOnly = true)
    public List<Membresia> obtenerTodas() {
        return membresiaRepository.findAllWithCliente();
    }

    @Transactional(readOnly = true)
    public Membresia obtenerPorId(Long id) {
        return membresiaRepository.findWithClienteById(id)
                .orElseThrow(() ->
                        new RuntimeException("Membresía no encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Membresia> obtenerPorCliente(Long clienteId) {
        return membresiaRepository
                .findByClienteIdOrderByFechaInicioDesc(clienteId);
    }

    // Actualizar estado de membresías vencidas
    public void actualizarVencimientos() {

        LocalDate hoy = LocalDate.now();

        List<Membresia> membresias = membresiaRepository.findAll();

        for (Membresia membresia : membresias) {

            if (membresia.getEstado() == EstadoMembresia.ACTIVA
                    && membresia.getFechaVencimiento() != null
                    && membresia.getFechaVencimiento().isBefore(hoy)) {

                membresia.setEstado(EstadoMembresia.VENCIDA);
            }
        }

        membresiaRepository.saveAll(membresias);
    }
}
