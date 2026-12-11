package com.oursour.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private static final String PEDIDO = """
            {"shippingAddress": "Av. Providencia 1234", "city": "Santiago",
             "items": [{"productId": 1, "quantity": 2}]}""";

    private String login(String email, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = mapper.readTree(body);
        return json.get("token").asText();
    }

    @Test
    void pedidoSinTokenEsRechazado() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(PEDIDO))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cliente@oursour.cl\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Correo o contraseña incorrectos"));
    }

    @Test
    void clienteCreaPedidoConEnvioCalculado() throws Exception {
        String token = login("cliente@oursour.cl", "123456");

        mvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PEDIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(25980.0))
                .andExpect(jsonPath("$.shippingCost").value(3990.0))
                .andExpect(jsonPath("$.total").value(29970.0))
                .andExpect(jsonPath("$.user.email").value("cliente@oursour.cl"))
                .andExpect(content().string(not(containsString("password"))));

        mvc.perform(get("/api/orders/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].city").value("Santiago"));
    }

    @Test
    void soloAdminVeTodosLosPedidos() throws Exception {
        String cliente = login("cliente@oursour.cl", "123456");
        mvc.perform(get("/api/orders").header("Authorization", "Bearer " + cliente))
                .andExpect(status().isForbidden());

        String admin = login("admin@oursour.cl", "admin123");
        mvc.perform(get("/api/orders").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
    }
}
