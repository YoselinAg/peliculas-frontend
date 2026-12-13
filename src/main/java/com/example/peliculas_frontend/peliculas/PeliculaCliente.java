package com.example.peliculas_frontend.peliculas;

import com.example.peliculas_frontend.CatalogoEscritura;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
class PeliculaCliente {
    private static final String PELICULAS = "/api/peliculas";
    private static final String FICHA = PELICULAS + "/{id}";
    private final RestClient api;
    private final CatalogoEscritura escritura;

    PeliculaCliente(RestClient api, CatalogoEscritura escritura) {
        this.api = api;
        this.escritura = escritura;
    }

    List<PeliculaResumen> listar(String titulo, String genero, String actor) {
        return api.get()
                .uri(uri -> uri.path(PELICULAS)
                        .queryParam("titulo", "{titulo}")
                        .queryParam("genero", "{genero}")
                        .queryParam("actor", "{actor}")
                        .build(Map.of("titulo", titulo, "genero", genero, "actor", actor)))
                .retrieve()
                .requiredBody(new ParameterizedTypeReference<List<PeliculaResumen>>() {});
    }

    PeliculaResumen consultar(long id) {
        return api.get().uri(FICHA, id).retrieve().requiredBody(PeliculaResumen.class);
    }

    void crear(PeliculaFormulario datos) {
        escritura.enviar(api.post().uri(PELICULAS).contentType(MediaType.APPLICATION_JSON)
                .body(datos));
    }

    void actualizar(long id, PeliculaFormulario datos) {
        escritura.enviar(api.put().uri(FICHA, id).contentType(MediaType.APPLICATION_JSON)
                .body(datos));
    }

    void eliminar(long id) {
        escritura.enviar(api.delete().uri(FICHA, id));
    }
}
