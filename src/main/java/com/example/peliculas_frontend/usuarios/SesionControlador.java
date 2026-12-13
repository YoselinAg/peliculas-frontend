package com.example.peliculas_frontend.usuarios;

import com.example.peliculas_frontend.CatalogoEscritura.AccesoCatalogoVencido;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.Locale;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Controller
@ControllerAdvice
class SesionControlador {
    private static final Pattern PARTES_USUARIO = Pattern.compile("[a-zA-Z0-9]+");

    @GetMapping("/iniciar-sesion")
    String formulario(Principal usuario) {
        return usuario == null ? "usuarios/iniciar-sesion" : "redirect:/peliculas";
    }

    @ModelAttribute("usuarioActual")
    CuentaVisible usuarioActual(Principal usuario) {
        if (usuario == null) {
            return null;
        }
        String nombre = usuario.getName();
        String iniciales = PARTES_USUARIO.matcher(nombre).results()
                .limit(2)
                .map(MatchResult::group)
                .map(parte -> parte.substring(0, 1))
                .collect(Collectors.joining());
        return new CuentaVisible(nombre, iniciales.isEmpty() ? "?" : iniciales.toUpperCase(Locale.ROOT));
    }

    @ModelAttribute("esAdministrador")
    boolean esAdministrador(HttpServletRequest request) {
        return request.isUserInRole("ADMIN");
    }

    @ExceptionHandler(AccesoCatalogoVencido.class)
    String accesoVencido(HttpServletRequest request, HttpServletResponse response, Authentication autenticacion) {
        new SecurityContextLogoutHandler().logout(request, response, autenticacion);
        return "redirect:/iniciar-sesion?caducada";
    }

    record CuentaVisible(String nombre, String iniciales) {}
}
