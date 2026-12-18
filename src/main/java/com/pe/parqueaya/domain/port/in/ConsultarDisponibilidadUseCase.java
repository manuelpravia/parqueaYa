package com.pe.parqueaya.domain.port.in;

import com.pe.parqueaya.domain.model.Disponibilidad;

public interface ConsultarDisponibilidadUseCase {

    Disponibilidad consultar(String codigoSede);
}
