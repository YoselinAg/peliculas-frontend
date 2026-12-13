package com.example.peliculas_frontend.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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

@WebMvcTest(RegistroControlador.class)
@Import(UsuarioCliente.class)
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
        mvc.perform(post("/registro").param("nombre", "Cineva Demo")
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

        mvc.perform(post("/registro").param("nombre", "Cineva Demo")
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
        mvc.perform(post("/registro").param("nombre", "Cineva Demo")
                        .param("username", "con espacios").param("email", "cineva@ejemplo")
                        .param("password", "clave-demo").param("confirmarPassword", "otra-clave"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("correo completo")))
                .andExpect(content().string(containsString("Las contraseñas no coinciden")))
                .andExpect(content().string(containsString("guiones bajos")))
                .andExpect(content().string(not(containsString("otra-clave"))));
        gateway.verify();
    }
}
