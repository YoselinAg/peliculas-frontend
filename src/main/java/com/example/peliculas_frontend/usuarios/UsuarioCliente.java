package com.example.peliculas_frontend.usuarios;

import com.example.peliculas_frontend.CsrfApi;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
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

    String emitirAccesoCatalogo(String username, String password) {
        var csrf = CsrfApi.obtener(api, "/api/usuarios/csrf", "XSRF-TOKEN",
                headers -> headers.setBasicAuth(username, password, StandardCharsets.UTF_8));
        String token = api.post().uri("/api/usuarios/sesion/catalogo")
                .headers(csrf).retrieve().requiredBody(Credencial.class).token();
        if (token == null || token.isBlank()) {
            throw new RestClientException("Falta la credencial de catálogo");
        }
        return token;
    }

    void revocarAccesoCatalogo(String token) {
        api.delete().uri("/api/usuarios/sesion/catalogo").headers(headers -> headers.setBearerAuth(token))
                .retrieve().toBodilessEntity();
    }

    private record Credencial(String token) {}

    record Cuenta(String username, boolean enabled, List<String> roles) {}
}
