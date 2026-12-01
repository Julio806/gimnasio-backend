
package com.gimnasiolaroca.service;

import com.gimnasiolaroca.entity.Rol;
import com.gimnasiolaroca.entity.Usuario;
import com.gimnasiolaroca.repository.RolRepository;
import com.gimnasiolaroca.repository.UsuarioRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registrar usuario
    public Usuario guardar(String username, String password, Long rolId) {

        if (username == null || username.isBlank()) {
            throw new RuntimeException("El nombre de usuario es obligatorio");
        }

        if (password == null || password.isBlank()) {
            throw new RuntimeException("La contraseña es obligatoria");
        }

        validarPassword(password);

        if (rolId == null) {
            throw new RuntimeException("Debes seleccionar un rol");
        }

        String nombreUsuario = username.trim();

        if (usuarioRepository.existsByUsername(nombreUsuario)) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() ->
                        new RuntimeException("Rol no encontrado"));

        Usuario usuario = new Usuario();
        usuario.setUsername(nombreUsuario);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    // Consultar todos los usuarios
    @Transactional(readOnly = true)
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    // Consultar usuarios activos
    @Transactional(readOnly = true)
    public List<Usuario> obtenerActivos() {

        return usuarioRepository.findAll()
                .stream()
                .filter(usuario -> Boolean.TRUE.equals(usuario.getActivo()))
                .toList();
    }

    // Consultar usuario por ID
    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));
    }

    // Cambiar contraseña
    public Usuario cambiarPassword(Long id, String nuevaPassword) {

        if (nuevaPassword == null || nuevaPassword.isBlank()) {
            throw new RuntimeException("La nueva contraseña es obligatoria");
        }

        validarPassword(nuevaPassword);

        Usuario usuario = obtenerPorId(id);

        usuario.setPassword(passwordEncoder.encode(nuevaPassword));

        return usuarioRepository.save(usuario);
    }

    // Cambiar rol de usuario
    public Usuario cambiarRol(Long id, Long rolId) {

        if (rolId == null) {
            throw new RuntimeException("Debes seleccionar un rol");
        }

        Usuario usuario = obtenerPorId(id);

        Rol nuevoRol = rolRepository.findById(rolId)
                .orElseThrow(() ->
                        new RuntimeException("Rol no encontrado"));

        if (usuario.getRol().getId().equals(nuevoRol.getId())) {
            return usuario;
        }

        // Evitar que el usuario autenticado cambie su propio rol
        if (esUsuarioActual(usuario)) {
            throw new RuntimeException(
                    "No puedes modificar tu propio rol");
        }

        // Proteger al último administrador activo
        if (esAdministrador(usuario)
                && Boolean.TRUE.equals(usuario.getActivo())) {

            validarQueNoSeaUltimoAdministrador(usuario);
        }

        usuario.setRol(nuevoRol);

        return usuarioRepository.save(usuario);
    }

    // Desactivar usuario
    public Usuario desactivar(Long id) {

        Usuario usuario = obtenerPorId(id);

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            return usuario;
        }

        // Evitar desactivar la cuenta que está utilizando el sistema
        if (esUsuarioActual(usuario)) {
            throw new RuntimeException(
                    "No puedes desactivar tu propia cuenta");
        }

        // Proteger al último administrador activo
        if (esAdministrador(usuario)) {
            validarQueNoSeaUltimoAdministrador(usuario);
        }

        usuario.setActivo(false);

        return usuarioRepository.save(usuario);
    }

    // Reactivar usuario
    public Usuario activar(Long id) {

        Usuario usuario = obtenerPorId(id);

        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    // Validar que la contraseña tenga al menos 8 caracteres
    private void validarPassword(String password) {

        if (password.length() < 8) {
            throw new RuntimeException(
                    "La contraseña debe tener al menos 8 caracteres");
        }
    }

    // Comprobar si un usuario tiene el rol ADMIN
    private boolean esAdministrador(Usuario usuario) {

        return usuario.getRol() != null
                && "ADMIN".equalsIgnoreCase(
                usuario.getRol().getNombre());
    }

    // Evitar dejar el sistema sin administradores activos
    private void validarQueNoSeaUltimoAdministrador(Usuario usuario) {

        long administradoresActivos =
                usuarioRepository.countByRol_IdAndActivoTrue(
                        usuario.getRol().getId());

        if (administradoresActivos <= 1) {
            throw new RuntimeException(
                    "No puedes realizar esta operación porque es el último administrador activo");
        }
    }

    // Comprobar si el usuario es quien inició sesión
    private boolean esUsuarioActual(Usuario usuario) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && usuario.getUsername().equals(
                authentication.getName());
    }
}
