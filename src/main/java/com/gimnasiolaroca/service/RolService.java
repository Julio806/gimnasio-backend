
package com.gimnasiolaroca.service;

import com.gimnasiolaroca.entity.Rol;
import com.gimnasiolaroca.repository.RolRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    // Roles principales protegidos
    private static final List<String> ROLES_PROTEGIDOS =
            List.of("ADMIN", "EMPLEADO");

    // Registrar un nuevo rol
    public Rol guardar(Rol rol) {

        if (rol.getNombre() == null || rol.getNombre().isBlank()) {
            throw new RuntimeException("El nombre del rol es obligatorio");
        }

        String nombre = rol.getNombre().trim().toUpperCase();

        if (rolRepository.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El rol ya existe");
        }

        rol.setNombre(nombre);

        return rolRepository.save(rol);
    }

    // Consultar todos los roles
    @Transactional(readOnly = true)
    public List<Rol> obtenerTodos() {
        return rolRepository.findAll();
    }

    // Consultar rol por ID
    @Transactional(readOnly = true)
    public Rol obtenerPorId(Long id) {

        return rolRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rol no encontrado"));
    }

    // Actualizar rol
    public Rol actualizar(Long id, Rol datos) {

        Rol rol = obtenerPorId(id);

        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new RuntimeException("El nombre del rol es obligatorio");
        }

        String nuevoNombre = datos.getNombre().trim().toUpperCase();

        if (rol.getNombre().equalsIgnoreCase(nuevoNombre)) {
            return rol;
        }

        if (esRolProtegido(rol.getNombre())) {
            throw new RuntimeException(
                    "No puedes modificar el nombre de un rol principal del sistema");
        }

        if (esRolProtegido(nuevoNombre)) {
            throw new RuntimeException(
                    "Ese nombre está reservado para un rol principal del sistema");
        }

        if (rolRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new RuntimeException(
                    "Ya existe un rol con ese nombre");
        }

        rol.setNombre(nuevoNombre);

        return rolRepository.save(rol);
    }

    // Eliminar rol
    public void eliminar(Long id) {

        Rol rol = obtenerPorId(id);

        if (esRolProtegido(rol.getNombre())) {
            throw new RuntimeException(
                    "No puedes eliminar un rol principal del sistema");
        }

        if (rol.getUsuarios() != null && !rol.getUsuarios().isEmpty()) {
            throw new RuntimeException(
                    "No se puede eliminar un rol que tiene usuarios asignados");
        }

        rolRepository.delete(rol);
    }

    // Comprobar si es un rol principal
    private boolean esRolProtegido(String nombre) {

        return nombre != null &&
                ROLES_PROTEGIDOS.stream()
                        .anyMatch(rol -> rol.equalsIgnoreCase(nombre.trim()));
    }
}
