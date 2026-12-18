package com.pe.parqueaya.infrastructure.adapter.in.mcp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pe.parqueaya.domain.exception.RecursoNoEncontradoException;
import com.pe.parqueaya.domain.exception.ReglaDeNegocioException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Servidor MCP (Streamable HTTP, respuestas JSON). Publica cada McpTool del contexto; no se modifica. */
@RestController
@RequestMapping("/mcp")
public class McpController {

    private static final List<String> VERSIONES = List.of("2025-11-25", "2025-06-18", "2025-03-26", "2024-11-05");
    private static final String ORIGEN_LOCAL = "https?://(localhost|127\\.0\\.0\\.1)(:\\d+)?";

    private final Map<String, McpTool> tools = new TreeMap<>();
    private final ObjectMapper json;

    public McpController(List<McpTool> tools, ObjectMapper json) {
        tools.forEach(t -> this.tools.put(t.nombre(), t));
        this.json = json;
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> recibir(@RequestBody JsonNode peticion,
                                          @RequestHeader(value = "Origin", required = false) String origen) {
        if (origen != null && !origen.matches(ORIGEN_LOCAL)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!peticion.hasNonNull("id")) {
            return ResponseEntity.accepted().build();
        }
        JsonNode id = peticion.get("id");
        String metodo = peticion.path("method").asText();
        JsonNode params = peticion.path("params");
        return ResponseEntity.ok(switch (metodo) {
            case "initialize" -> McpJson.resultado(id, inicializar(params));
            case "ping" -> McpJson.resultado(id, Map.of());
            case "tools/list" -> McpJson.resultado(id, McpJson.mapa("tools", tools.values().stream().map(this::describir).toList()));
            case "tools/call" -> llamar(id, params);
            default -> McpJson.error(id, -32601, "Metodo no soportado: " + metodo);
        });
    }

    @GetMapping
    public ResponseEntity<Void> sinStream() {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
    }

    private Map<String, Object> inicializar(JsonNode params) {
        String pedida = params.path("protocolVersion").asText();
        return McpJson.mapa(
                "protocolVersion", VERSIONES.contains(pedida) ? pedida : VERSIONES.get(1),
                "capabilities", McpJson.mapa("tools", McpJson.mapa("listChanged", false)),
                "serverInfo", McpJson.mapa("name", "parqueaya", "version", "1.0.0"),
                "instructions", "Estacionamientos de ParqueaYa. Sedes: LIMA-CENTRO y MIRAFLORES. Placas con formato AAA-000.");
    }

    private Map<String, Object> describir(McpTool tool) {
        return McpJson.mapa(
                "name", tool.nombre(),
                "description", tool.descripcion(),
                "inputSchema", tool.esquemaEntrada(),
                "annotations", McpJson.mapa("readOnlyHint", tool.soloLectura(), "destructiveHint", !tool.soloLectura()));
    }

    private Map<String, Object> llamar(JsonNode id, JsonNode params) {
        McpTool tool = tools.get(params.path("name").asText());
        if (tool == null) {
            return McpJson.error(id, -32602, "Herramienta desconocida: " + params.path("name").asText());
        }
        try {
            String salida = json.writeValueAsString(tool.ejecutar(params.path("arguments")));
            return McpJson.resultado(id, contenido(salida, false));
        } catch (RecursoNoEncontradoException | ReglaDeNegocioException | IllegalArgumentException
                 | UnsupportedOperationException ex) {
            return McpJson.resultado(id, contenido(ex.getMessage(), true));
        } catch (JsonProcessingException ex) {
            return McpJson.error(id, -32603, "No se pudo serializar la respuesta");
        }
    }

    private static Map<String, Object> contenido(String texto, boolean esError) {
        return McpJson.mapa("content", List.of(McpJson.mapa("type", "text", "text", texto)), "isError", esError);
    }
}
