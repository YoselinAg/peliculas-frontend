package com.example.peliculas_frontend.peliculas;

import com.example.peliculas_frontend.usuarios.SesionCaducada;
import com.example.peliculas_frontend.usuarios.CuentaSesion;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

@Component
class CriticaCliente {
    private final RestClient api;

    CriticaCliente(RestClient api) {
        this.api = api;
    }

    List<Critica> listar(long peliculaId, CuentaSesion cuenta) {
        try {
            return api.get().uri("/api/criticas/pelicula/{id}", peliculaId)
                    .headers(headers -> headers.setBearerAuth(cuenta.tokenCatalogo()))
                    .retrieve().requiredBody(new ParameterizedTypeReference<List<Critica>>() {});
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new SesionCaducada();
        }
    }

    NotaMedia notaMedia(long peliculaId, CuentaSesion cuenta) {
        try {
            return api.get().uri("/api/criticas/nota-media/{id}", peliculaId)
                    .headers(headers -> headers.setBearerAuth(cuenta.tokenCatalogo()))
                    .retrieve().requiredBody(NotaMedia.class);
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new SesionCaducada();
        }
    }

    void crear(long peliculaId, CriticaFormulario datos, CuentaSesion cuenta) {
        try {
            api.post().uri("/api/criticas")
                    .headers(headers -> headers.setBearerAuth(cuenta.tokenCatalogo()))
                    .body(new Alta(peliculaId, datos.valoracion(), datos.nota()))
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new SesionCaducada();
        }
    }

    record Critica(String username, String valoracion, int nota, LocalDate fecha) {}
    record NotaMedia(double media, long numeroCriticas) {}
    private record Alta(long peliculaId, String valoracion, int nota) {}
}
