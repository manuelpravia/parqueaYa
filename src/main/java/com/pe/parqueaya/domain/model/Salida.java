package com.pe.parqueaya.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Resultado de registrar la salida de un vehiculo. */
public record Salida(String placa, String sede, LocalDateTime ingreso, LocalDateTime salida, long minutos,
                     BigDecimal monto) {
}
