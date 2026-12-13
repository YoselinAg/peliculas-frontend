package com.example.peliculas_frontend.usuarios;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
class SesionAutenticacion implements AuthenticationProvider {
    private static final Pattern USUARIO = Pattern.compile("[a-zA-Z0-9_.-]{3,100}");
    private final UsuarioCliente usuarios;

    SesionAutenticacion(UsuarioCliente usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public Authentication authenticate(Authentication solicitud) {
        String username = solicitud.getName();
        String password = (String) solicitud.getCredentials();
        if (!USUARIO.matcher(username).matches() || password == null || password.isBlank()
                || password.length() > 72 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        UsuarioCliente.Cuenta cuenta;
        try {
            cuenta = usuarios.autenticar(username.toLowerCase(Locale.ROOT), password);
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new BadCredentialsException("Credenciales inválidas");
        } catch (RestClientException ex) {
            throw new AuthenticationServiceException("El servicio de usuarios no está disponible", ex);
        }
        if (!cuenta.enabled()) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        if (cuenta.username() == null || cuenta.roles() == null || cuenta.roles().isEmpty()) {
            throw new AuthenticationServiceException("Respuesta inválida del servicio de usuarios");
        }
        String token = null;
        if (cuenta.roles().contains("ROLE_ADMIN")) {
            try {
                token = usuarios.emitirAccesoCatalogo(cuenta.username(), password);
            } catch (RestClientException ex) {
                throw new AuthenticationServiceException("No se pudo habilitar el acceso administrativo", ex);
            }
        }
        return UsernamePasswordAuthenticationToken.authenticated(new CuentaSesion(cuenta.username(), token), null,
                AuthorityUtils.createAuthorityList(cuenta.roles()));
    }

    @Override
    public boolean supports(Class<?> tipo) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(tipo);
    }
}
