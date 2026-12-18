package com.pe.parqueaya.domain.port.out;

import java.util.List;
import java.util.Optional;

import com.pe.parqueaya.domain.model.Sede;
import com.pe.parqueaya.domain.model.Ticket;

public interface ParqueoRepositoryPort {

    List<Sede> sedes();

    Optional<Sede> buscarSede(String codigo);

    long contarAbiertos(String codigoSede);

    Optional<Ticket> buscarAbierto(String placa);

    Ticket guardar(Ticket ticket);
}
