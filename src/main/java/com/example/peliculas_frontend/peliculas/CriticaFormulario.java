package com.example.peliculas_frontend.peliculas;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record CriticaFormulario(
        @NotBlank(message = "Escribe tu crítica.")
        @Size(max = 10000, message = "La crítica admite hasta 10 000 caracteres.")
        String valoracion,

        @NotNull(message = "Selecciona una nota.")
        @Min(value = 1, message = "La nota debe estar entre 1 y 10.")
        @Max(value = 10, message = "La nota debe estar entre 1 y 10.")
        Integer nota) {}
