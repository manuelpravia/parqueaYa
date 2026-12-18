package com.pe.parqueaya.domain.model;

/** Espacios de una sede en este momento. */
public record Disponibilidad(String sede, int capacidad, long ocupados, long libres) {
}
