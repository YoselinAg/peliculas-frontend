package com.example.peliculas_frontend.usuarios;

import java.io.Serializable;
import java.security.Principal;

public record CuentaSesion(String getName, String tokenCatalogo) implements Principal, Serializable {
    @Override
    public String toString() {
        return getName;
    }
}
