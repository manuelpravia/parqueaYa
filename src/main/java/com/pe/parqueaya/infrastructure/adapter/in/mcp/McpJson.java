package com.pe.parqueaya.infrastructure.adapter.in.mcp;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Utilidades JSON-RPC 2.0 y JSON Schema para el servidor MCP. */
public final class McpJson {

    private McpJson() {
    }

    public static Map<String, Object> mapa(Object... claveValor) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < claveValor.length; i += 2) {
            m.put((String) claveValor[i], claveValor[i + 1]);
        }
        return m;
    }

    public static Map<String, Object> resultado(JsonNode id, Object result) {
        return mapa("jsonrpc", "2.0", "id", id, "result", result);
    }

    public static Map<String, Object> error(JsonNode id, int codigo, String mensaje) {
        return mapa("jsonrpc", "2.0", "id", id, "error", mapa("code", codigo, "message", mensaje));
    }

    /** Esquema de un objeto: propiedades y nombres de las obligatorias. */
    public static Map<String, Object> objeto(Map<String, Object> propiedades, String... requeridas) {
        return mapa("type", "object", "properties", propiedades, "required", List.of(requeridas));
    }

    public static Map<String, Object> texto(String descripcion) {
        return mapa("type", "string", "description", descripcion);
    }

    public static String argTexto(JsonNode args, String nombre) {
        String valor = args.path(nombre).asText("").trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Falta el argumento " + nombre);
        }
        return valor;
    }
}
