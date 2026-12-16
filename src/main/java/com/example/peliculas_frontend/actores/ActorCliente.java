package com.example.peliculas_frontend.actores;

import com.example.peliculas_frontend.CatalogoEscritura;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class ActorCliente {
    private static final String ACTORES = "/api/actores";
    private static final String FICHA = ACTORES + "/{id}";

    private final RestClient api;
    private final CatalogoEscritura escritura;

    ActorCliente(RestClient api, CatalogoEscritura escritura) {
        this.api = api;
        this.escritura = escritura;
    }

    public List<ActorFicha> listar(String nombre, String paisNacimiento) {
        return api.get()
                .uri(uri -> uri.path(ACTORES)
                        .queryParam("nombre", "{nombre}")
                        .queryParam("paisNacimiento", "{pais}")
                        .build(Map.of("nombre", nombre, "pais", paisNacimiento)))
                .retrieve()
                .requiredBody(new ParameterizedTypeReference<List<ActorFicha>>() {});
    }

    ActorFicha consultar(long id) {
        return api.get().uri(FICHA, id).retrieve().requiredBody(ActorFicha.class);
    }

    void crear(ActorFormulario datos) {
        escritura.enviar(api.post().uri(ACTORES).contentType(MediaType.APPLICATION_JSON)
                .body(datos));
    }

    void actualizar(long id, ActorFormulario datos) {
        escritura.enviar(api.put().uri(FICHA, id).contentType(MediaType.APPLICATION_JSON)
                .body(datos));
    }

    void eliminar(long id) {
        escritura.enviar(api.delete().uri(FICHA, id));
    }
}
