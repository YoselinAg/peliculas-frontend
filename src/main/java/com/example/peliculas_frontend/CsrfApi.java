package com.example.peliculas_frontend;

import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.HttpCookie;
import java.util.function.Consumer;

public final class CsrfApi {
    private CsrfApi() {}

    public static Consumer<HttpHeaders> obtener(RestClient api, String ruta, String nombreCookie,
                                                Consumer<HttpHeaders> autenticacion) {
        var respuesta = api.get().uri(ruta).headers(autenticacion).retrieve().toEntity(Token.class);
        Token token = respuesta.getBody();
        String cookie = respuesta.getHeaders().getOrEmpty(HttpHeaders.SET_COOKIE).stream()
                .flatMap(valor -> HttpCookie.parse(valor).stream())
                .filter(valor -> nombreCookie.equals(valor.getName()))
                .map(valor -> valor.getName() + "=" + valor.getValue())
                .findFirst().orElseThrow(() -> new RestClientException("Falta la cookie CSRF"));
        if (token == null || token.headerName() == null || token.token() == null) {
            throw new RestClientException("Falta el token CSRF");
        }
        return headers -> {
            autenticacion.accept(headers);
            headers.set(HttpHeaders.COOKIE, cookie);
            headers.set(token.headerName(), token.token());
        };
    }

    private record Token(String headerName, String token) {}
}
