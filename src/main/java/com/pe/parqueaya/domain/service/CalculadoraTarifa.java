package com.pe.parqueaya.domain.service;

import java.math.BigDecimal;

/** Tarifa de ParqueaYa: 15 minutos de cortesia, S/ 4.00 por hora o fraccion y tope de S/ 30.00. */
public class CalculadoraTarifa {

    static final long MINUTOS_CORTESIA = 15;
    static final BigDecimal TARIFA_HORA = new BigDecimal("4.00");
    static final BigDecimal TOPE = new BigDecimal("30.00");

    public BigDecimal calcular(long minutos) {
        if (minutos < 0) {
            throw new IllegalArgumentException("Los minutos no pueden ser negativos");
        }
        if (minutos <= MINUTOS_CORTESIA) {
            return BigDecimal.ZERO.setScale(2);
        }

        long horas = minutos / 60 + (minutos % 60 == 0 ? 0 : 1);
        BigDecimal monto = TARIFA_HORA.multiply(BigDecimal.valueOf(horas));
        return monto.compareTo(TOPE) > 0 ? TOPE.setScale(2) : monto.setScale(2);
    }
}
