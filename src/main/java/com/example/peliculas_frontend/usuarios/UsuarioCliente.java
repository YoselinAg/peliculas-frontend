package com.example.peliculas_frontend.usuarios;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class UsuarioCliente {
    private final RestClient api;

    UsuarioCliente(RestClient api) {
        this.api = api;
    }

    void registrar(RegistroFormulario datos) {
        api.post().uri("/api/usuarios/registro").body(datos).retrieve().toBodilessEntity();
    }
}
