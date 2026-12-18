package com.pe.parqueaya.infrastructure.adapter.in.mcp.tools;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.pe.parqueaya.domain.port.in.ConsultarDisponibilidadUseCase;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpJson;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpTool;

@Component
public class ConsultarDisponibilidadTool implements McpTool {

    private final ConsultarDisponibilidadUseCase consultarDisponibilidad;

    public ConsultarDisponibilidadTool(ConsultarDisponibilidadUseCase consultarDisponibilidad) {
        this.consultarDisponibilidad = consultarDisponibilidad;
    }

    @Override
    public String nombre() {
        return "consultar_disponibilidad";
    }

    @Override
    public String descripcion() {
        return "Consulta la disponibilidad de una sede. Sedes: LIMA-CENTRO y MIRAFLORES. "
                + "Devuelve sede, capacidad, ocupados y libres. Solo lectura.";
    }

    @Override
    public Map<String, Object> esquemaEntrada() {
        return McpJson.objeto(
                Map.of("sede", McpJson.texto("Código de sede (LIMA-CENTRO o MIRAFLORES)")),
                "sede");
    }

    @Override
    public boolean soloLectura() {
        return true;
    }

    @Override
    public Object ejecutar(JsonNode argumentos) {
        var disponibilidad = consultarDisponibilidad.consultar(McpJson.argTexto(argumentos, "sede"));
        return McpJson.mapa(
                "sede", disponibilidad.sede(),
                "capacidad", disponibilidad.capacidad(),
                "ocupados", disponibilidad.ocupados(),
                "libres", disponibilidad.libres());
    }
}
