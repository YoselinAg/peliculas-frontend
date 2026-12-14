package com.example.peliculas_frontend.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({RegistroControlador.class, SesionControlador.class})
@Import({UsuarioCliente.class, SesionSeguridad.class, SesionAutenticacion.class})
class RegistroControladorTests {
    @Autowired MockMvc mvc;

    @TestBean
    RestClient api;

    private static MockRestServiceServer gateway;

    static RestClient api() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://gateway.test");
        gateway = MockRestServiceServer.bindTo(builder).build();
        return builder.build();
    }

    @Test
    void enviaElRegistroAlGatewayYRedirigeAlConfirmar() throws Exception {
        gateway.reset();
        gateway.expect(requestTo("http://gateway.test/api/usuarios/registro"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.email").value("cineva@example.test"))
                .andExpect(jsonPath("$.confirmarPassword").doesNotExist())
                .andRespond(withStatus(HttpStatus.CREATED));

        mvc.perform(get("/registro")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Crear cuenta")));
        mvc.perform(post("/registro").with(csrf()).param("nombre", "Cineva Demo")
                        .param("username", "cineva.demo").param("email", "cineva@example.test")
                        .param("password", "clave-demo").param("confirmarPassword", "clave-demo"))
                .andExpect(redirectedUrl("/registro"))
                .andExpect(flash().attribute("registroCorrecto", true));
        gateway.verify();
    }

    @Test
    void muestraElConflictoSinVolverAEnviarLaContrasenaAlNavegador() throws Exception {
        gateway.reset();
        gateway.expect(requestTo("http://gateway.test/api/usuarios/registro"))
                .andRespond(withStatus(HttpStatus.CONFLICT));

        mvc.perform(post("/registro").with(csrf()).param("nombre", "Cineva Demo")
                        .param("username", "cineva.demo").param("email", "cineva@example.test")
                        .param("password", "clave-demo").param("confirmarPassword", "clave-demo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ya está registrado")))
                .andExpect(content().string(not(containsString("clave-demo"))));
        gateway.verify();
    }
    @Test
    void rechazaLosDatosInvalidosAntesDeLlamarAlGateway() throws Exception {
        gateway.reset();
        mvc.perform(post("/registro").with(csrf()).param("nombre", "Cineva Demo")
                        .param("username", "con espacios").param("email", "cineva@ejemplo")
                        .param("password", "clave-demo").param("confirmarPassword", "otra-clave"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("correo completo")))
                .andExpect(content().string(containsString("Las contraseñas no coinciden")))
                .andExpect(content().string(containsString("guiones bajos")))
                .andExpect(content().string(not(containsString("otra-clave"))));
        gateway.verify();
    }

    @Test
    void iniciaSesionConRolesSinGuardarLaContrasenaYCierraSesion() throws Exception {
        gateway.reset();
        gateway.expect(requestTo("http://gateway.test/api/usuarios/sesion"))
                .andExpect(header("Authorization", "Basic YWRtaW4uZGVtbzpjbGF2ZS1kZW1v"))
                .andRespond(withStatus(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"username":"admin.demo","enabled":true,"roles":["ROLE_ADMIN"]}
                                """));

        gateway.expect(requestTo("http://gateway.test/api/usuarios/csrf"))
                .andRespond(withStatus(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                        .header("Set-Cookie", "XSRF-TOKEN=csrf-cookie; Path=/")
                        .body("""
                                {"headerName":"X-XSRF-TOKEN","token":"csrf-cabecera"}
                                """));
        gateway.expect(requestTo("http://gateway.test/api/usuarios/sesion/catalogo"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Cookie", "XSRF-TOKEN=csrf-cookie"))
                .andExpect(header("X-XSRF-TOKEN", "csrf-cabecera"))
                .andRespond(withStatus(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"token":"credencial-de-prueba"}
                                """));
        gateway.expect(requestTo("http://gateway.test/api/usuarios/sesion/catalogo"))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header("Authorization", "Bearer credencial-de-prueba"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        MockHttpSession sesion = (MockHttpSession) mvc.perform(post("/iniciar-sesion").with(csrf())
                        .param("username", "admin.demo").param("password", "clave-demo"))
                .andExpect(redirectedUrl("/peliculas")).andReturn().getRequest().getSession(false);
        SecurityContext contexto = (SecurityContext) sesion.getAttribute("SPRING_SECURITY_CONTEXT");
        assertThat(contexto.getAuthentication().getName()).isEqualTo("admin.demo");
        assertThat(contexto.getAuthentication().getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
        assertThat(contexto.getAuthentication().getCredentials()).isNull();

        mvc.perform(get("/registro").session(sesion)).andExpect(status().isOk())
                .andExpect(content().string(containsString("cuenta-cabecera")))
                .andExpect(content().string(containsString(">AD</span>")))
                .andExpect(content().string(containsString(">admin.demo</span>")))
                .andExpect(content().string(containsString("href=\"/peliculas\"")))
                .andExpect(content().string(containsString("href=\"/actores\"")))
                .andExpect(content().string(containsString("action=\"/cerrar-sesion\"")))
                .andExpect(content().string(not(containsString(">Registrarse</a>"))))
                .andExpect(content().string(not(containsString(">Iniciar sesión</a>"))));

        mvc.perform(post("/cerrar-sesion").session(sesion))
                .andExpect(status().isForbidden());
        assertThat(sesion.isInvalid()).isFalse();
        mvc.perform(post("/cerrar-sesion").session(sesion).with(csrf()))
                .andExpect(redirectedUrl("/iniciar-sesion?salida"));
        assertThat(sesion.isInvalid()).isTrue();

        mvc.perform(get("/iniciar-sesion").param("salida", "")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Has cerrado sesión.")))
                .andExpect(content().string(containsString(">Registrarse</a>")))
                .andExpect(content().string(containsString(">Iniciar sesión</a>")))
                .andExpect(content().string(not(containsString("cuenta-cabecera"))));
        gateway.verify();
    }

    @Test
    void impideQueUnUsuarioNormalAbraOEnvieFormulariosAdministrativos() throws Exception {
        mvc.perform(get("/actores"))
                .andExpect(redirectedUrl("/iniciar-sesion"));
        mvc.perform(get("/actores").with(user("persona").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/registro").with(user("persona").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("href=\"/actores\""))));
        mvc.perform(get("/actores/nuevo"))
                .andExpect(redirectedUrl("/iniciar-sesion"));
        mvc.perform(get("/peliculas/1/editar").with(user("persona").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/actores").with(csrf()).with(user("persona").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/usuarios").with(user("persona").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/criticas/1/eliminar").with(csrf()).with(user("persona").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazaCredencialesIncorrectasYProtegeElFormularioConCsrf() throws Exception {
        gateway.reset();
        mvc.perform(get("/iniciar-sesion")).andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")));
        mvc.perform(post("/iniciar-sesion").param("username", "admin.demo").param("password", "clave-demo"))
                .andExpect(status().isForbidden());

        gateway.expect(requestTo("http://gateway.test/api/usuarios/sesion"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));
        mvc.perform(post("/iniciar-sesion").with(csrf()).param("username", "admin.demo")
                        .param("password", "clave-demo"))
                .andExpect(redirectedUrl("/iniciar-sesion?error"));
        gateway.verify();
    }
}
