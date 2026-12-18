package com.pe.parqueaya.infrastructure.adapter.in.mcp.tools;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.pe.parqueaya.domain.port.in.ListarSedesUseCase;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpJson;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpTool;

// TODO RN-2: crea ConsultarDisponibilidadTool en este paquete (consultar_disponibilidad, solo lectura)
// TODO RN-3: crea RegistrarSalidaTool en este paquete (registrar_salida, modifica datos)
// Puedes pedirlas en el chat con el skill /nueva-tool-mcp que ya trae el proyecto.

/** Tool de ejemplo: publica el caso de uso ListarSedesUseCase. */
@Component
public class ListarSedesTool implements McpTool {

    private final ListarSedesUseCase listarSedes;

    public ListarSedesTool(ListarSedesUseCase listarSedes) {
        this.listarSedes = listarSedes;
    }

    @Override
    public String nombre() {
        return "listar_sedes";
    }

    @Override
    public String descripcion() {
        return "Lista las sedes de ParqueaYa con su codigo, nombre y capacidad total. Solo lectura.";
    }

    @Override
    public Map<String, Object> esquemaEntrada() {
        return McpJson.objeto(Map.of());
    }

    @Override
    public boolean soloLectura() {
        return true;
    }

    @Override
    public Object ejecutar(JsonNode argumentos) {
        return listarSedes.listar().stream()
                .map(s -> McpJson.mapa("codigo", s.codigo(), "nombre", s.nombre(), "capacidad", s.capacidad()))
                .toList();
    }
}
