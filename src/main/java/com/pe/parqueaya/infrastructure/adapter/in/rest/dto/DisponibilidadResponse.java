package com.pe.parqueaya.infrastructure.adapter.in.rest.dto;

public record DisponibilidadResponse(String sede, int capacidad, long ocupados, long libres) {
}
