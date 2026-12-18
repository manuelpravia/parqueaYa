package com.pe.parqueaya.infrastructure.adapter.in.rest;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pe.parqueaya.domain.exception.RecursoNoEncontradoException;
import com.pe.parqueaya.domain.model.Disponibilidad;
import com.pe.parqueaya.domain.port.in.ConsultarDisponibilidadUseCase;
import com.pe.parqueaya.domain.port.in.ListarSedesUseCase;
import com.pe.parqueaya.domain.port.in.RegistrarSalidaUseCase;

@WebMvcTest(ParqueoController.class)
class ParqueoControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ListarSedesUseCase listarSedes;

    @MockBean
    private ConsultarDisponibilidadUseCase consultarDisponibilidad;

    @MockBean
    private RegistrarSalidaUseCase registrarSalida;

    @Test
    void devuelveLaDisponibilidad() throws Exception {
        when(consultarDisponibilidad.consultar("LIMA-CENTRO")).thenReturn(new Disponibilidad("LIMA-CENTRO", 50, 3, 47));
        mvc.perform(get("/api/sedes/LIMA-CENTRO/disponibilidad"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libres").value(47));
    }

    @Test
    void sedeInexistenteDevuelve404() throws Exception {
        when(consultarDisponibilidad.consultar("XX")).thenThrow(new RecursoNoEncontradoException("No existe la sede XX"));
        mvc.perform(get("/api/sedes/XX/disponibilidad"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la sede XX"));
    }
}
