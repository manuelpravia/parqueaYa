package com.pe.parqueaya.infrastructure.adapter.in.mcp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class McpControllerTest {

    @Autowired
    private MockMvc mvc;

    private ResultActions llamar(String metodo, String params) throws Exception {
        return mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"" + metodo + "\",\"params\":" + params + "}"))
                .andExpect(status().isOk());
    }

    @Test
    void initializeDevuelveElServidorParqueaYa() throws Exception {
        llamar("initialize", "{\"protocolVersion\":\"2025-06-18\",\"capabilities\":{}}")
                .andExpect(jsonPath("$.result.protocolVersion").value("2025-06-18"))
                .andExpect(jsonPath("$.result.serverInfo.name").value("parqueaya"));
    }

    @Test
    void unaNotificacionResponde202() throws Exception {
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}"))
                .andExpect(status().isAccepted());
    }

    @Test
    void listarSedesDevuelveLasDosSedes() throws Exception {
        llamar("tools/call", "{\"name\":\"listar_sedes\",\"arguments\":{}}")
                .andExpect(jsonPath("$.result.isError").value(false))
                .andExpect(jsonPath("$.result.content[0].text").value(containsString("MIRAFLORES")));
    }

    @Test
    void consultarDisponibilidadDevuelveResumenDeLaSede() throws Exception {
        llamar("tools/call", "{\"name\":\"consultar_disponibilidad\",\"arguments\":{\"sede\":\"LIMA-CENTRO\"}}")
                .andExpect(jsonPath("$.result.isError").value(false))
                .andExpect(jsonPath("$.result.content[0].text").value(containsString("LIMA-CENTRO")))
                .andExpect(jsonPath("$.result.content[0].text").value(containsString("capacidad")))
                .andExpect(jsonPath("$.result.content[0].text").value(containsString("ocupados")))
                .andExpect(jsonPath("$.result.content[0].text").value(containsString("libres")));
    }

    @Test
    void consultarDisponibilidadSinSedeDevuelveErrorDeArgumento() throws Exception {
        llamar("tools/call", "{\"name\":\"consultar_disponibilidad\",\"arguments\":{}}")
                .andExpect(jsonPath("$.result.isError").value(true))
                .andExpect(jsonPath("$.result.content[0].text").value(containsString("sede")));
    }

    @Test
    void unOrigenExternoRecibe403() throws Exception {
        mvc.perform(post("/mcp").header("Origin", "https://evil.example").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"ping\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getRespondeMetodoNoPermitido() throws Exception {
        mvc.perform(get("/mcp")).andExpect(status().isMethodNotAllowed());
    }
}
