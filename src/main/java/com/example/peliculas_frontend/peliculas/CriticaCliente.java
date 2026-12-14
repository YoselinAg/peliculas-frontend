package com.example.peliculas_frontend.peliculas;

import com.example.peliculas_frontend.usuarios.SesionCaducada;
import com.example.peliculas_frontend.usuarios.CuentaSesion;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
class CriticaCliente {
    private final RestClient api;

    CriticaCliente(RestClient api) {
        this.api = api;
    }

    List<Critica> listar(long peliculaId) {
        return api.get().uri("/api/criticas/pelicula/{id}", peliculaId)
                .retrieve().requiredBody(new ParameterizedTypeReference<List<Critica>>() {});
    }

    NotaMedia notaMedia(long peliculaId) {
        return api.get().uri("/api/criticas/nota-media/{id}", peliculaId)
                .retrieve().requiredBody(NotaMedia.class);
    }

    Map<Long, NotaMedia> medias(List<Long> peliculaIds) {
        return api.get().uri(uri -> uri.path("/api/criticas/notas-medias")
                        .queryParam("peliculaIds", peliculaIds).build())
                .retrieve().requiredBody(new ParameterizedTypeReference<Map<Long, NotaMedia>>() {});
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
