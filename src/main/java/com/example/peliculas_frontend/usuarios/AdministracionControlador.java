package com.example.peliculas_frontend.usuarios;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
class AdministracionControlador {
    private static final Pattern TILDES = Pattern.compile("\\p{M}+");
    private static final int FILAS_POR_PAGINA = 10;
    private static final String LISTADO_USUARIOS = "redirect:/admin/usuarios";
    private static final String FORMULARIO_USUARIO = "admin/usuario-formulario";
    private final AdministracionCliente api;

    AdministracionControlador(AdministracionCliente api) {
        this.api = api;
    }

    @GetMapping("/usuarios")
    String usuarios(@AuthenticationPrincipal CuentaSesion cuenta,
                    @RequestParam(name = "q", defaultValue = "") String busqueda,
                    @RequestParam(defaultValue = "1") int pagina, Model modelo) {
        String filtro = busqueda.strip();
        String consulta = normalizar(filtro);
        var usuarios = api.usuarios(cuenta).stream()
                .filter(usuario -> normalizar(usuario.nombre()).contains(consulta)
                        || normalizar(usuario.email()).contains(consulta))
                .toList();
        modelo.addAttribute("q", filtro);
        modelo.addAttribute("usuarios", paginar(usuarios, pagina, modelo));
        return "admin/usuarios";
    }

    @GetMapping("/usuarios/nuevo")
    String nuevo(Model modelo) {
        modelo.addAttribute("usuarioFormulario", new UsuarioAdminFormulario(null, null, null, null, null));
        return FORMULARIO_USUARIO;
    }

    @GetMapping("/usuarios/{id}/editar")
    String editar(@PathVariable long id, @AuthenticationPrincipal CuentaSesion cuenta, Model modelo) {
        var usuario = api.usuario(id, cuenta);
        modelo.addAttribute("usuarioId", id);
        modelo.addAttribute("usuarioFormulario", new UsuarioAdminFormulario(
                usuario.username(), usuario.nombre(), usuario.email(), null, null));
        return FORMULARIO_USUARIO;
    }

    @PostMapping("/usuarios")
    String crear(@Valid @ModelAttribute("usuarioFormulario") UsuarioAdminFormulario datos,
                 BindingResult errores, @AuthenticationPrincipal CuentaSesion cuenta,
                 Model modelo, RedirectAttributes redirect) {
        return guardar(null, datos, errores, cuenta, modelo, redirect);
    }

    @PostMapping("/usuarios/{id}")
    String actualizar(@PathVariable long id, @Valid @ModelAttribute("usuarioFormulario") UsuarioAdminFormulario datos,
                       BindingResult errores, @AuthenticationPrincipal CuentaSesion cuenta,
                       Model modelo, RedirectAttributes redirect) {
        return guardar(id, datos, errores, cuenta, modelo, redirect);
    }

    private String guardar(Long id, UsuarioAdminFormulario datos, BindingResult errores, CuentaSesion cuenta,
                           Model modelo, RedirectAttributes redirect) {
        modelo.addAttribute("usuarioId", id);
        validarClave(datos, id == null, errores);
        if (errores.hasErrors()) {
            return FORMULARIO_USUARIO;
        }
        try {
            if (id == null) {
                api.crear(datos, cuenta);
                redirect.addFlashAttribute("aviso", "Usuario creado.");
            } else {
                api.editar(id, datos, cuenta);
                redirect.addFlashAttribute("aviso", "Usuario actualizado.");
            }
            return LISTADO_USUARIOS;
        } catch (HttpClientErrorException.Conflict ex) {
            modelo.addAttribute("error", "Ese nombre de usuario o correo ya está registrado.");
        } catch (HttpClientErrorException.BadRequest ex) {
            modelo.addAttribute("error", "Revisa los datos del usuario.");
        }
        return FORMULARIO_USUARIO;
    }

    private void validarClave(UsuarioAdminFormulario datos, boolean obligatorio, BindingResult errores) {
        String clave = datos.password();
        String confirmacion = datos.confirmarPassword();
        if (clave == null || clave.isEmpty()) {
            if (obligatorio || (confirmacion != null && !confirmacion.isEmpty())) {
                errores.rejectValue("password", "password.requerida", "Escribe una contraseña.");
            }
            return;
        }
        if (clave.isBlank() || clave.length() < 8 || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            errores.rejectValue("password", "password.invalida", "Usa al menos 8 caracteres y hasta 72 bytes.");
        } else if (!clave.equals(confirmacion)) {
            errores.rejectValue("confirmarPassword", "password.distinta", "Las contraseñas no coinciden.");
        }
    }

    @PostMapping("/usuarios/{id}/desactivar")
    String desactivar(@PathVariable long id, @AuthenticationPrincipal CuentaSesion cuenta,
                      @RequestParam(defaultValue = "1") int pagina,
                      @RequestParam(name = "q", defaultValue = "") String busqueda, RedirectAttributes redirect) {
        try {
            api.desactivar(id, cuenta);
            redirect.addFlashAttribute("aviso", "Usuario desactivado.");
        } catch (HttpClientErrorException.Conflict ex) {
            redirect.addFlashAttribute("error", "No puedes desactivar tu propia cuenta.");
        }
        redirect.addAttribute("pagina", pagina);
        if (!busqueda.isBlank()) {
            redirect.addAttribute("q", busqueda.strip());
        }
        return LISTADO_USUARIOS;
    }

    @GetMapping("/criticas")
    String criticas(@AuthenticationPrincipal CuentaSesion cuenta,
                    @RequestParam(name = "q", defaultValue = "") String busqueda,
                    @RequestParam(defaultValue = "1") int pagina, Model modelo) {
        String filtro = busqueda.strip();
        String consulta = normalizar(filtro);
        var coincidencias = api.criticas(cuenta).stream()
                .filter(critica -> normalizar(critica.username()).contains(consulta))
                .toList();
        var criticas = paginar(coincidencias, pagina, modelo);
        modelo.addAttribute("q", filtro);
        modelo.addAttribute("criticas", criticas);
        Map<Long, String> titulos = Map.of();
        if (!criticas.isEmpty()) {
            try {
                titulos = api.peliculas().stream().collect(Collectors.toMap(
                        AdministracionCliente.TituloPelicula::id, AdministracionCliente.TituloPelicula::titulo));
            } catch (RestClientException ex) {
                modelo.addAttribute("catalogoNoDisponible", true);
            }
        }
        modelo.addAttribute("titulosPeliculas", titulos);
        return "admin/criticas";
    }

    private String normalizar(String texto) {
        return TILDES.matcher(Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD))
                .replaceAll("");
    }

    private <T> List<T> paginar(List<T> filas, int solicitada, Model modelo) {
        int total = filas.size();
        int paginas = total == 0 ? 1 : (total - 1) / FILAS_POR_PAGINA + 1;
        int actual = Math.max(1, Math.min(solicitada, paginas));
        int desde = (actual - 1) * FILAS_POR_PAGINA;
        int hasta = desde + Math.min(FILAS_POR_PAGINA, total - desde);
        modelo.addAttribute("total", total);
        modelo.addAttribute("pagina", actual);
        modelo.addAttribute("paginas", paginas);
        return filas.subList(desde, hasta);
    }

    @PostMapping("/criticas/{id}/eliminar")
    String eliminarCritica(@PathVariable long id, @AuthenticationPrincipal CuentaSesion cuenta,
                           @RequestParam(defaultValue = "1") int pagina,
                      @RequestParam(name = "q", defaultValue = "") String busqueda, RedirectAttributes redirect) {
        api.eliminarCritica(id, cuenta);
        redirect.addFlashAttribute("aviso", "Crítica eliminada.");
        redirect.addAttribute("pagina", pagina);
        if (!busqueda.isBlank()) {
            redirect.addAttribute("q", busqueda.strip());
        }
        return "redirect:/admin/criticas";
    }

    @ExceptionHandler(RestClientException.class)
    ModelAndView error(RestClientException error) {
        boolean ausente = error instanceof HttpClientErrorException.NotFound;
        ModelAndView vista = new ModelAndView("admin/error", ausente ? HttpStatus.NOT_FOUND : HttpStatus.BAD_GATEWAY);
        vista.addObject("mensaje", ausente ? "El registro ya no está disponible."
                : "No se pudo completar la operación. Inténtalo más tarde.");
        return vista;
    }
}
