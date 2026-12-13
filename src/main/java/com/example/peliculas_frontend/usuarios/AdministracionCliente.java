package com.example.peliculas_frontend.usuarios;

import com.example.peliculas_frontend.CsrfApi;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Component
class AdministracionCliente {
    private final RestClient api;

    AdministracionCliente(RestClient api) {
        this.api = api;
    }

    List<Usuario> usuarios(CuentaSesion cuenta) {
        return autenticado(() -> api.get().uri("/api/usuarios").headers(bearer(cuenta))
                .retrieve().requiredBody(new ParameterizedTypeReference<List<Usuario>>() {}));
    }

    Usuario usuario(long id, CuentaSesion cuenta) {
        return autenticado(() -> api.get().uri("/api/usuarios/{id}", id).headers(bearer(cuenta))
                .retrieve().requiredBody(Usuario.class));
    }

    void crear(UsuarioAdminFormulario datos, CuentaSesion cuenta) {
        autenticado(() -> api.post().uri("/api/usuarios").headers(csrf(cuenta))
                .body(datos.peticion()).retrieve().toBodilessEntity());
    }

    void editar(long id, UsuarioAdminFormulario datos, CuentaSesion cuenta) {
        autenticado(() -> api.put().uri("/api/usuarios/{id}", id).headers(csrf(cuenta))
                .body(datos.peticion()).retrieve().toBodilessEntity());
    }

    void desactivar(long id, CuentaSesion cuenta) {
        autenticado(() -> api.delete().uri("/api/usuarios/{id}", id).headers(csrf(cuenta))
                .retrieve().toBodilessEntity());
    }

    List<Critica> criticas(CuentaSesion cuenta) {
        return autenticado(() -> api.get().uri("/api/criticas").headers(bearer(cuenta))
                .retrieve().requiredBody(new ParameterizedTypeReference<List<Critica>>() {}));
    }

    List<TituloPelicula> peliculas() {
        return api.get().uri("/api/peliculas").retrieve()
                .requiredBody(new ParameterizedTypeReference<List<TituloPelicula>>() {});
    }

    void eliminarCritica(long id, CuentaSesion cuenta) {
        autenticado(() -> api.delete().uri("/api/criticas/{id}", id).headers(bearer(cuenta))
                .retrieve().toBodilessEntity());
    }

    private Consumer<HttpHeaders> csrf(CuentaSesion cuenta) {
        return CsrfApi.obtener(api, "/api/usuarios/csrf", "XSRF-TOKEN", bearer(cuenta));
    }

    private Consumer<HttpHeaders> bearer(CuentaSesion cuenta) {
        if (cuenta == null || cuenta.tokenCatalogo() == null) {
            throw new SesionCaducada();
        }
        return headers -> headers.setBearerAuth(cuenta.tokenCatalogo());
    }

    private <T> T autenticado(Supplier<T> peticion) {
        try {
            return peticion.get();
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new SesionCaducada();
        }
    }

    record TituloPelicula(long id, String titulo) {}
    record Usuario(long id, String username, String nombre, String email, boolean enabled, List<String> roles) {}
    record Critica(long id, String username, long peliculaId, String valoracion, int nota, LocalDate fecha) {}
}
