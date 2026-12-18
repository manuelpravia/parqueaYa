# Plantilla: tool MCP

```java
package com.pe.parqueaya.infrastructure.adapter.in.mcp.tools;

@Component
public class <Nombre>Tool implements McpTool {

    private final <CasoDeUso>UseCase casoDeUso;

    public <Nombre>Tool(<CasoDeUso>UseCase casoDeUso) {
        this.casoDeUso = casoDeUso;
    }

    public String nombre() { return "<verbo_objeto>"; }

    public String descripcion() { return "<que hace>. <que devuelve>. <si modifica datos>"; }

    public Map<String, Object> esquemaEntrada() {
        return McpJson.objeto(Map.of("<arg>", McpJson.texto("<descripcion>")), "<arg>");
    }

    public boolean soloLectura() { return <true|false>; }

    public Object ejecutar(JsonNode argumentos) {
        var r = casoDeUso.<metodo>(McpJson.argTexto(argumentos, "<arg>"));
        return McpJson.mapa("<campo>", r.<campo>(), ...);
    }
}
```

Ejemplo completo: `ListarSedesTool`.
