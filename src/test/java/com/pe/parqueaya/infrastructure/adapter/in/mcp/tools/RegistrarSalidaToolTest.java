package com.pe.parqueaya.infrastructure.adapter.in.mcp.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pe.parqueaya.domain.model.Salida;
import com.pe.parqueaya.domain.port.in.RegistrarSalidaUseCase;

class RegistrarSalidaToolTest {

    private final RegistrarSalidaUseCase registrarSalida = Mockito.mock(RegistrarSalidaUseCase.class);
    private final RegistrarSalidaTool tool = new RegistrarSalidaTool(registrarSalida);
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void givenPlacaAbierta_whenEjecutar_thenDevuelveDatosDeSalida() throws Exception {
        var salida = new Salida(
                "GHI-321",
                "MIRAFLORES",
                LocalDateTime.parse("2026-12-10T09:45:00"),
                LocalDateTime.parse("2026-12-10T10:30:00"),
                45,
                new BigDecimal("4.00"));
        when(registrarSalida.registrar("GHI-321")).thenReturn(salida);

        Object resultado = tool.ejecutar(json.readTree("{\"placa\":\"GHI-321\"}"));

        assertThat(resultado).isEqualTo(Map.of(
                "placa", "GHI-321",
                "sede", "MIRAFLORES",
                "minutos", 45L,
                "monto", new BigDecimal("4.00")));
        assertThat(tool.soloLectura()).isFalse();
        verify(registrarSalida).registrar("GHI-321");
    }

    @Test
    void givenPlacaAusente_whenEjecutar_thenFallaSinInvocarElCasoDeUso() throws Exception {
        assertThatThrownBy(() -> tool.ejecutar(json.readTree("{}")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("placa");

        verifyNoInteractions(registrarSalida);
    }
}
