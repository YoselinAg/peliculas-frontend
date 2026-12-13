package com.example.peliculas_frontend.usuarios;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
class RegistroControlador {
    private final UsuarioCliente usuarios;

    RegistroControlador(UsuarioCliente usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/registro")
    String formulario(Model modelo) {
        modelo.addAttribute("registroFormulario", new RegistroFormulario(null, null, null, null, null));
        return "usuarios/registro";
    }

    @PostMapping("/registro")
    String registrar(@Valid @ModelAttribute RegistroFormulario datos, BindingResult validacion,
                     Model modelo, RedirectAttributes redireccion) {
        if (datos.password() != null && datos.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            validacion.rejectValue("password", "password.longitud", "La contraseña supera el tamaño permitido.");
        }
        if (!validacion.hasFieldErrors("password") && !validacion.hasFieldErrors("confirmarPassword")
                && !datos.password().equals(datos.confirmarPassword())) {
            validacion.rejectValue("confirmarPassword", "password.distinta", "Las contraseñas no coinciden.");
        }
        if (validacion.hasErrors()) {
            return "usuarios/registro";
        }

        try {
            usuarios.registrar(datos);
            redireccion.addFlashAttribute("registroCorrecto", true);
            return "redirect:/registro";
        } catch (HttpClientErrorException.Conflict ex) {
            modelo.addAttribute("error", "Ese nombre de usuario o correo ya está registrado.");
        } catch (HttpClientErrorException.BadRequest ex) {
            modelo.addAttribute("error", "Revisa los datos e inténtalo de nuevo.");
        } catch (RestClientException ex) {
            modelo.addAttribute("error", "El registro no está disponible en este momento. Inténtalo más tarde.");
        }
        return "usuarios/registro";
    }
}
