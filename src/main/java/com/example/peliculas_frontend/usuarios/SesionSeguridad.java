package com.example.peliculas_frontend.usuarios;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.DefaultRedirectStrategy;

@Configuration
@EnableWebSecurity
class SesionSeguridad {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        DefaultRedirectStrategy redireccion = new DefaultRedirectStrategy();

        return http.authorizeHttpRequests(reglas -> reglas.anyRequest().permitAll())
                .formLogin(sesion -> sesion.loginPage("/iniciar-sesion")
                        .defaultSuccessUrl("/peliculas", true)
                        .failureHandler((request, response, error) -> redireccion.sendRedirect(
                                request, response, error instanceof AuthenticationServiceException
                                        ? "/iniciar-sesion?servicio" : "/iniciar-sesion?error")))
                .logout(sesion -> sesion.logoutUrl("/cerrar-sesion").logoutSuccessUrl("/iniciar-sesion?salida"))
                .build();
    }
}
