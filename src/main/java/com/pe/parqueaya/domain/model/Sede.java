package com.pe.parqueaya.domain.model;

/** Sede de estacionamiento con su capacidad total de espacios. */
public record Sede(String codigo, String nombre, int capacidad) {

    public Sede {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("el codigo de la sede es obligatorio");
        }
        if (capacidad <= 0) {
            throw new IllegalArgumentException("la capacidad debe ser mayor que 0");
        }
    }
}
