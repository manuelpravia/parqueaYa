# Instrucciones de Copilot — ParqueaYa

- Mantén la arquitectura hexagonal y respeta las responsabilidades de cada capa.
- El paquete `domain` contiene el modelo, las reglas de negocio y los puertos. No debe depender de Spring ni de Jakarta.
- Los adaptadores de entrada deben invocar los casos de uso definidos en `domain/port/in`; no implementes reglas de negocio en los adaptadores.
- Para crear una tool MCP, agrega una clase anotada con `@Component` en `adapter/in/mcp/tools` que implemente `McpTool`.
- Las tools MCP deben delegar la operación en un caso de uso; no modifiques `McpController` para registrar una tool nueva.
- Representa los montos con `BigDecimal`, nunca con `float` ni `double`, y conserva una escala de dos decimales usando una política de redondeo explícita.