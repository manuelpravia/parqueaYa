---
name: nueva-tool-mcp
description: 'Plantilla para publicar un caso de uso de ParqueaYa como tool del servidor MCP. Usar solo cuando el usuario la invoque con /nueva-tool-mcp.'
argument-hint: '<nombre_tool> - <caso de uso> - <argumentos> - <lectura|escritura>'
disable-model-invocation: true
---
# Nueva tool MCP en ParqueaYa

Recibes el nombre de la tool, el caso de uso que publica, sus argumentos y si modifica datos.

## Pasos
1. Crea la clase en `src/main/java/com/pe/parqueaya/infrastructure/adapter/in/mcp/tools/`
   siguiendo [la plantilla](./plantilla-tool.md). No modifiques `McpController`.
2. Inyecta el caso de uso de `domain/port/in` por constructor; nunca el repositorio.
3. Declara el esquema con `McpJson.objeto(...)`: cada argumento con `McpJson.texto(...)` y en
   la lista de obligatorios.
4. Si la tool modifica datos, `soloLectura()` devuelve false y la descripcion lo advierte.
5. Ejecuta `mvn -q test` y muestra el resumen.

## Antes de terminar
- Recuerda reiniciar la aplicacion y el servidor MCP en VS Code para ver la tool nueva.
- Muestra un ejemplo de `tools/call` en JSON-RPC para Postman.
