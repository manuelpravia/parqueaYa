package com.pe.parqueaya.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.pe.parqueaya.domain.model.Sede;
import com.pe.parqueaya.domain.model.Ticket;
import com.pe.parqueaya.domain.port.out.ParqueoRepositoryPort;

/** Datos de ejemplo en memoria: se reinician al arrancar la aplicacion. */
public class InMemoryParqueoRepository implements ParqueoRepositoryPort {

    private final List<Sede> sedes = List.of(
            new Sede("LIMA-CENTRO", "Lima Centro", 50),
            new Sede("MIRAFLORES", "Miraflores", 30));

    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();

    public InMemoryParqueoRepository() {
        abrir("ABC-123", "LIMA-CENTRO", "2026-12-10T08:20:00");
        abrir("XYZ-789", "LIMA-CENTRO", "2026-12-10T10:20:00");
        abrir("DEF-456", "LIMA-CENTRO", "2026-12-10T00:30:00");
        abrir("GHI-321", "MIRAFLORES", "2026-12-10T09:45:00");
    }

    private void abrir(String placa, String sede, String ingreso) {
        tickets.put(placa, Ticket.abrir(placa, sede, LocalDateTime.parse(ingreso)));
    }

    @Override
    public List<Sede> sedes() {
        return sedes;
    }

    @Override
    public Optional<Sede> buscarSede(String codigo) {
        return sedes.stream().filter(s -> s.codigo().equals(codigo)).findFirst();
    }

    @Override
    public long contarAbiertos(String codigoSede) {
        return tickets.values().stream().filter(t -> t.abierto() && t.sede().equals(codigoSede)).count();
    }

    @Override
    public Optional<Ticket> buscarAbierto(String placa) {
        return Optional.ofNullable(tickets.get(placa)).filter(Ticket::abierto);
    }

    @Override
    public Ticket guardar(Ticket ticket) {
        tickets.put(ticket.placa(), ticket);
        return ticket;
    }
}
