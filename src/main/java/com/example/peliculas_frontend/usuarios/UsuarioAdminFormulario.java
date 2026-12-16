package com.example.peliculas_frontend.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record UsuarioAdminFormulario(
        @NotBlank(message = "Escribe un nombre de usuario.")
        @Pattern(regexp = "[a-zA-Z0-9_.-]{3,100}", message = "Usa de 3 a 100 letras, números, puntos o guiones.")
        String username,
        @NotBlank(message = "Escribe el nombre.")
        @Size(max = 150, message = "El nombre admite hasta 150 caracteres.")
        @Pattern(regexp = "[^\\p{Cntrl}]+", message = "El nombre contiene caracteres no válidos.")
        String nombre,
        @NotBlank(message = "Escribe el correo electrónico.")
        @Email(regexp = "[^@\\s]+@[^@\\s]+\\.[a-zA-Z0-9-]{2,}", message = "Escribe un correo completo.")
        @Size(max = 254, message = "El correo admite hasta 254 caracteres.")
        String email,
        String password,
        String confirmarPassword) {

    Peticion peticion() {
        return new Peticion(username, nombre, email, password == null || password.isEmpty() ? null : password);
    }

    @Override
    public String toString() {
        return "UsuarioAdminFormulario";
    }

    record Peticion(String username, String nombre, String email, String password) {
        @Override
        public String toString() {
            return "PeticionUsuario";
        }
    }
}
