package com.gimnasiolaroca.controller;

import com.gimnasiolaroca.dto.auth.LoginRequestDTO;
import com.gimnasiolaroca.dto.auth.LoginResponseDTO;
import com.gimnasiolaroca.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Iniciar sesión
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequestDTO request) {

        try {
            AuthService.LoginResult resultado =
                    authService.login(
                            request.getUsername(),
                            request.getPassword()
                    );

            LoginResponseDTO response = new LoginResponseDTO(
                    resultado.token(),
                    resultado.usuarioId(),
                    resultado.username(),
                    resultado.rol()
            );

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException exception) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Usuario o contraseña incorrectos");

        } catch (Exception exception) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error al iniciar sesión");
        }
    }
}
