package com.example.peliculas_frontend.usuarios;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroFormulario(
        @NotBlank(message = "Escribe un nombre de usuario.")
        @Pattern(regexp = "[a-zA-Z0-9_.-]{3,100}",
                message = "Usa de 3 a 100 letras, números, puntos, guiones o guiones bajos.")
        String username,

        @NotBlank(message = "Escribe tu nombre.")
        @Size(max = 150, message = "El nombre admite hasta 150 caracteres.")
        @Pattern(regexp = "[^\\p{Cntrl}]+", message = "El nombre contiene caracteres no válidos.")
        String nombre,

        @NotBlank(message = "Escribe tu correo electrónico.")
        @Email(regexp = "[^@\\s]+@[^@\\s]+\\.[a-zA-Z0-9-]{2,}",
                message = "Escribe un correo completo, como nombre@ejemplo.com.")
        @Size(max = 254, message = "El correo admite hasta 254 caracteres.")
        String email,

        @NotBlank(message = "Escribe una contraseña.")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
        String password,

        @JsonIgnore
        @NotBlank(message = "Repite la contraseña.")
        String confirmarPassword) {

    @Override
    public String toString() {
        return "RegistroFormulario";
    }
}
