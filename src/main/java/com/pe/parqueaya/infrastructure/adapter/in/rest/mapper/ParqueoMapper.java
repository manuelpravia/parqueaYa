package com.pe.parqueaya.infrastructure.adapter.in.rest.mapper;

import com.pe.parqueaya.domain.model.Disponibilidad;
import com.pe.parqueaya.domain.model.Salida;
import com.pe.parqueaya.domain.model.Sede;
import com.pe.parqueaya.infrastructure.adapter.in.rest.dto.DisponibilidadResponse;
import com.pe.parqueaya.infrastructure.adapter.in.rest.dto.SalidaResponse;
import com.pe.parqueaya.infrastructure.adapter.in.rest.dto.SedeResponse;

public final class ParqueoMapper {

    private ParqueoMapper() {
    }

    public static SedeResponse toResponse(Sede s) {
        return new SedeResponse(s.codigo(), s.nombre(), s.capacidad());
    }

    public static DisponibilidadResponse toResponse(Disponibilidad d) {
        return new DisponibilidadResponse(d.sede(), d.capacidad(), d.ocupados(), d.libres());
    }

    public static SalidaResponse toResponse(Salida s) {
        return new SalidaResponse(s.placa(), s.sede(), s.ingreso(), s.salida(), s.minutos(), s.monto());
    }
}
