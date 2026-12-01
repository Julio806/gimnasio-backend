package com.gimnasiolaroca.service;

import com.gimnasiolaroca.entity.Usuario;
import com.gimnasiolaroca.repository.UsuarioRepository;
import com.gimnasiolaroca.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UsuarioRepository usuarioRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResult login(String username, String password) {

        // Validar las credenciales mediante Spring Security
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                username,
                                password
                        )
                );

        // Obtener el usuario autenticado
        String usernameAutenticado = authentication.getName();

        Usuario usuario = usuarioRepository
                .findByUsername(usernameAutenticado)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        // Generar el token JWT
        String token = jwtService.generateToken(
                (org.springframework.security.core.userdetails.UserDetails)
                        authentication.getPrincipal()
        );

        // Devolver los datos necesarios para la respuesta
        return new LoginResult(
                token,
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol().getNombre()
        );
    }

    // Resultado del inicio de sesión
    public record LoginResult(
            String token,
            Long usuarioId,
            String username,
            String rol
    ) {}
}
