package com.example.peliculas_frontend.usuarios;

import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.web.client.RestClientException;

@Configuration
@EnableWebSecurity
class SesionSeguridad {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http, UsuarioCliente usuarios) throws Exception {
        DefaultRedirectStrategy redireccion = new DefaultRedirectStrategy();

        return http.authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/actores/nuevo", "/peliculas/nueva",
                                "/actores/{id}/editar", "/actores/{id}/eliminar",
                                "/peliculas/{id}/editar", "/peliculas/{id}/eliminar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/peliculas/{id}/criticas").authenticated()
                        .requestMatchers(HttpMethod.POST, "/actores", "/actores/**",
                                "/peliculas", "/peliculas/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .formLogin(sesion -> sesion.loginPage("/iniciar-sesion")
                        .defaultSuccessUrl("/peliculas", true)
                        .failureHandler((request, response, error) -> redireccion.sendRedirect(
                                request, response, error instanceof AuthenticationServiceException
                                        ? "/iniciar-sesion?servicio" : "/iniciar-sesion?error")))
                .logout(sesion -> sesion.logoutUrl("/cerrar-sesion")
                        .addLogoutHandler((request, response, autenticacion) -> {
                            if (autenticacion != null && autenticacion.getPrincipal() instanceof CuentaSesion cuenta
                                    && cuenta.tokenCatalogo() != null) {
                                try {
                                    usuarios.revocarAccesoCatalogo(cuenta.tokenCatalogo());
                                } catch (RestClientException ex) {
                                    // El cierre local sigue disponible si falla el Gateway.
                                }
                            }
                        })
                        .logoutSuccessUrl("/iniciar-sesion?salida"))
                .build();
    }
}
