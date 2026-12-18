package com.pe.parqueaya.domain.port.in;

import com.pe.parqueaya.domain.model.Salida;

public interface RegistrarSalidaUseCase {

    Salida registrar(String placa);
}
