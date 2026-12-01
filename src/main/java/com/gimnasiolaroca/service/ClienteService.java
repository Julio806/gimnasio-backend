
package com.gimnasiolaroca.service;

import com.gimnasiolaroca.entity.Cliente;
import com.gimnasiolaroca.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // Registrar cliente
    public Cliente guardar(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    // Obtener todos los clientes
    @Transactional(readOnly = true)
    public List<Cliente> obtenerTodos() {
        return clienteRepository.findAll();
    }

    // Obtener clientes activos
    @Transactional(readOnly = true)
    public List<Cliente> obtenerActivos() {
        return clienteRepository.findAll()
                .stream()
                .filter(Cliente::getActivo)
                .toList();
    }

    // Buscar cliente por ID
    @Transactional(readOnly = true)
    public Cliente obtenerPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado"));
    }

    // Actualizar información del cliente
    public Cliente actualizar(Long id, Cliente datos) {

        Cliente cliente = obtenerPorId(id);

        cliente.setNombre(datos.getNombre());
        cliente.setApellidos(datos.getApellidos());
        cliente.setTelefono(datos.getTelefono());
        cliente.setCorreo(datos.getCorreo());

        return clienteRepository.save(cliente);
    }

    // Desactivar cliente
    public Cliente desactivar(Long id) {

        Cliente cliente = obtenerPorId(id);

        cliente.setActivo(false);

        return clienteRepository.save(cliente);
    }

    // Reactivar cliente
    public Cliente activar(Long id) {

        Cliente cliente = obtenerPorId(id);

        cliente.setActivo(true);

        return clienteRepository.save(cliente);
    }
}
