package com.pe.parqueaya.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.pe.parqueaya.domain.exception.RecursoNoEncontradoException;
import com.pe.parqueaya.domain.model.Disponibilidad;
import com.pe.parqueaya.domain.model.Salida;
import com.pe.parqueaya.domain.model.Sede;
import com.pe.parqueaya.domain.model.Ticket;
import com.pe.parqueaya.domain.port.in.ConsultarDisponibilidadUseCase;
import com.pe.parqueaya.domain.port.in.ListarSedesUseCase;
import com.pe.parqueaya.domain.port.in.RegistrarSalidaUseCase;
import com.pe.parqueaya.domain.port.out.ParqueoRepositoryPort;
import com.pe.parqueaya.domain.service.CalculadoraTarifa;

public class ParqueoService implements ListarSedesUseCase, ConsultarDisponibilidadUseCase, RegistrarSalidaUseCase {

    private static final Logger log = LoggerFactory.getLogger(ParqueoService.class);

    private final ParqueoRepositoryPort repositorio;
    private final Clock reloj;
    private final CalculadoraTarifa calculadora = new CalculadoraTarifa();

    public ParqueoService(ParqueoRepositoryPort repositorio, Clock reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    @Override
    public List<Sede> listar() {
        return repositorio.sedes();
    }

    @Override
    public Disponibilidad consultar(String codigoSede) {
        Sede sede = repositorio.buscarSede(normalizar(codigoSede))
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la sede " + codigoSede));
        long ocupados = repositorio.contarAbiertos(sede.codigo());
        return new Disponibilidad(sede.codigo(), sede.capacidad(), ocupados, sede.capacidad() - ocupados);
    }

    @Override
    public Salida registrar(String placa) {
        Ticket ticket = repositorio.buscarAbierto(normalizar(placa))
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay un ticket abierto para la placa " + placa));
        LocalDateTime ahora = LocalDateTime.now(reloj);
        long minutos = Duration.between(ticket.ingreso(), ahora).toMinutes();
        BigDecimal monto = calculadora.calcular(minutos);
        Ticket cerrado = repositorio.guardar(ticket.cerrar(ahora, monto));
        log.info("salida registrada placa={} sede={} minutos={} monto={}", cerrado.placa(), cerrado.sede(), minutos, monto);
        return new Salida(cerrado.placa(), cerrado.sede(), cerrado.ingreso(), ahora, minutos, monto);
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
