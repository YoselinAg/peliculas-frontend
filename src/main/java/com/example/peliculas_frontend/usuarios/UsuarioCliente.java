package com.example.peliculas_frontend.usuarios;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
class UsuarioCliente {
    private final RestClient api;

    UsuarioCliente(RestClient api) {
        this.api = api;
    }

    void registrar(RegistroFormulario datos) {
        api.post().uri("/api/usuarios/registro").body(datos).retrieve().toBodilessEntity();
    }
    Cuenta autenticar(String username, String password) {
        return api.get().uri("/api/usuarios/sesion")
                .headers(headers -> headers.setBasicAuth(username, password, StandardCharsets.UTF_8))
                .retrieve().requiredBody(Cuenta.class);
    }

    record Cuenta(String username, boolean enabled, List<String> roles) {}
}
