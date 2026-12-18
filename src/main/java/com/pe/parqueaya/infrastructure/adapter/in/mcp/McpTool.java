package com.pe.parqueaya.infrastructure.adapter.in.mcp;

import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

/** Una herramienta que el servidor MCP publica en tools/list y ejecuta en tools/call. */
public interface McpTool {

    String nombre();

    String descripcion();

    Map<String, Object> esquemaEntrada();

    boolean soloLectura();

    Object ejecutar(JsonNode argumentos);
}
