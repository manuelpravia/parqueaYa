package com.pe.parqueaya.infrastructure.adapter.in.mcp.tools;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.pe.parqueaya.domain.port.in.RegistrarSalidaUseCase;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpJson;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpTool;

@Component
public class RegistrarSalidaTool implements McpTool {

    private final RegistrarSalidaUseCase registrarSalida;

    public RegistrarSalidaTool(RegistrarSalidaUseCase registrarSalida) {
        this.registrarSalida = registrarSalida;
    }

    @Override
    public String nombre() {
        return "registrar_salida";
    }

    @Override
    public String descripcion() {
        return "Registra la salida de un vehículo y cierra su ticket. Devuelve placa, sede, minutos y monto. "
                + "Modifica datos.";
    }

    @Override
    public Map<String, Object> esquemaEntrada() {
        return McpJson.objeto(
                Map.of("placa", McpJson.texto("Placa del vehículo con formato AAA-000")),
                "placa");
    }

    @Override
    public boolean soloLectura() {
        return false;
    }

    @Override
    public Object ejecutar(JsonNode argumentos) {
        var salida = registrarSalida.registrar(McpJson.argTexto(argumentos, "placa"));
        return McpJson.mapa(
                "placa", salida.placa(),
                "sede", salida.sede(),
                "minutos", salida.minutos(),
                "monto", salida.monto());
    }
}
