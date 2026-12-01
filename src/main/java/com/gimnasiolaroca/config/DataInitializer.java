
package com.gimnasiolaroca.config;

import com.gimnasiolaroca.entity.Rol;
import com.gimnasiolaroca.entity.Usuario;
import com.gimnasiolaroca.repository.RolRepository;
import com.gimnasiolaroca.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Value("${app.bootstrap.admin-password:}")
    private String adminPassword;

    @Value("${app.bootstrap.employee-password:}")
    private String employeePassword;

    @Bean
    public CommandLineRunner inicializarDatos(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // 1. Crear roles si todavía no existen
            Rol rolAdmin = rolRepository
                    .findByNombreIgnoreCase("ADMIN")
                    .orElseGet(() -> {
                        Rol nuevoRol = new Rol();
                        nuevoRol.setNombre("ADMIN");
                        return rolRepository.save(nuevoRol);
                    });

            Rol rolEmpleado = rolRepository
                    .findByNombreIgnoreCase("EMPLEADO")
                    .orElseGet(() -> {
                        Rol nuevoRol = new Rol();
                        nuevoRol.setNombre("EMPLEADO");
                        return rolRepository.save(nuevoRol);
                    });

            // 2. Crear administrador si no existe
            if (!usuarioRepository.existsByUsername("admin")) {

                if (adminPassword == null || adminPassword.isBlank()) {
                    throw new IllegalStateException(
                            "Falta configurar la contraseña inicial del administrador."
                    );
                }

                Usuario administrador = new Usuario();

                administrador.setUsername("admin");
                administrador.setPassword(
                        passwordEncoder.encode(adminPassword)
                );
                administrador.setActivo(true);
                administrador.setRol(rolAdmin);

                usuarioRepository.save(administrador);

                System.out.println("Usuario administrador inicial creado.");

            } else {
                System.out.println("El usuario administrador ya existe.");
            }

            // 3. Crear empleado si no existe
            if (!usuarioRepository.existsByUsername("empleado")) {

                if (employeePassword == null || employeePassword.isBlank()) {
                    throw new IllegalStateException(
                            "Falta configurar la contraseña inicial del empleado."
                    );
                }

                Usuario empleado = new Usuario();

                empleado.setUsername("empleado");
                empleado.setPassword(
                        passwordEncoder.encode(employeePassword)
                );
                empleado.setActivo(true);
                empleado.setRol(rolEmpleado);

                usuarioRepository.save(empleado);

                System.out.println("Usuario empleado inicial creado.");

            } else {
                System.out.println("El usuario empleado ya existe.");
            }
        };
    }
}
