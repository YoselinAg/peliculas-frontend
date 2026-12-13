package com.example.peliculas_frontend;

import com.example.peliculas_frontend.usuarios.CuentaSesion;
import com.example.peliculas_frontend.usuarios.SesionCaducada;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class CatalogoEscritura {
    private final RestClient api;

    CatalogoEscritura(RestClient api) {
        this.api = api;
    }

    public void enviar(RestClient.RequestHeadersSpec<?> peticion) {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !(autenticacion.getPrincipal() instanceof CuentaSesion cuenta)
                || cuenta.tokenCatalogo() == null) {
            throw new SesionCaducada();
        }
        var csrf = CsrfApi.obtener(api, "/api/catalogo/csrf", "XSRF-TOKEN-CATALOGO", headers -> {});
        try {
            peticion.headers(csrf.andThen(headers -> headers.setBearerAuth(cuenta.tokenCatalogo())))
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new SesionCaducada();
        }
    }
}
