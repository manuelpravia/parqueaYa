package com.pe.parqueaya.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** parqueaya.hora-actual: reloj fijo del laboratorio (ISO, ej. 2026-12-10T10:30:00); vacio = hora real. */
@ConfigurationProperties(prefix = "parqueaya")
public record ParqueaYaProperties(String horaActual) {
}
