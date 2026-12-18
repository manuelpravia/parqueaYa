package com.pe.parqueaya.application.service;

import org.junit.jupiter.api.Test;
import com.pe.parqueaya.domain.exception.RecursoNoEncontradoException;
import com.pe.parqueaya.domain.model.Disponibilidad;
import com.pe.parqueaya.infrastructure.adapter.out.persistence.InMemoryParqueoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParqueoServiceTest {

    private final Clock reloj = Clock.fixed(LocalDateTime.parse("2026-12-10T10:30:00").toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private final ParqueoService servicio = new ParqueoService(new InMemoryParqueoRepository(), reloj);

    @Test
    void calculaLosEspaciosLibresDeLaSede() {
        Disponibilidad d = servicio.consultar("lima-centro");
        assertThat(d.ocupados()).isEqualTo(3);
        assertThat(d.libres()).isEqualTo(47);
    }

    @Test
    void unaSedeInexistenteLanzaNoEncontrado() {
        assertThatThrownBy(() -> servicio.consultar("NO-EXISTE")).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
