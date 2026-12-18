# ParqueaYa · proyecto base del taller

ParqueaYa administra estacionamientos en dos sedes de Lima. El microservicio (Spring Boot 3.3,
Java 17, arquitectura hexagonal) expone su logica por REST y por un **servidor MCP** que GitHub
Copilot usa como herramientas. Tu tarea es completar las tools MCP y crear los artefactos de
Copilot (instrucciones, skill y agente) que pide el enunciado.

## Ejecutar
Usa una ruta sin tildes ni espacios, por ejemplo `C:\cursos\parqueaya-base`.
```
mvn -q package                 # compila y ejecuta las pruebas
mvn spring-boot:run            # arranca en http://localhost:8080
mvn -q test -Dtest=Validador   # puntaje del taller (0 a 20)
```
- REST: http://localhost:8080/api/sedes
- MCP: http://localhost:8080/mcp (POST, JSON-RPC 2.0)
- Salud: http://localhost:8080/actuator/health
- Reloj del laboratorio: todas las salidas se calculan a las **2026-12-10 10:30**
  (`parqueaya.hora-actual` en `application.yml`).

### Detener la app
- Terminal abierta: `Ctrl+C`.
- Por URL: `POST http://localhost:8080/actuator/shutdown` -> **200** `{"message":"Shutting down, bye..."}`.
- Si cerraste la terminal y el 8080 sigue ocupado (PowerShell):
  ```
  Get-NetTCPConnection -LocalPort 8080 -State Listen | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
  ```

## Arquitectura
```
src/main/java/com/pe/parqueaya/
|-- domain/                 sin Spring ni Jakarta
|   |-- model/              Sede, Ticket, Disponibilidad, Salida
|   |-- exception/          RecursoNoEncontradoException, ReglaDeNegocioException
|   |-- service/            CalculadoraTarifa            (RN-3 pendiente)
|   `-- port/in, port/out   casos de uso y repositorio
|-- application/service/    ParqueoService
`-- infrastructure/
    |-- adapter/in/rest/    ParqueoController, GlobalExceptionHandler, dto/, mapper/
    |-- adapter/in/mcp/     McpController, McpTool, McpJson
    |   `-- tools/          ListarSedesTool (ejemplo)     (RN-2 y RN-3: tools nuevas)
    |-- adapter/out/persistence/InMemoryParqueoRepository
    `-- config/             BeanConfig, ParqueaYaProperties
```

## Endpoints REST
| Metodo | URL | Respuesta |
|---|---|---|
| GET | /api/sedes | 200 con las 2 sedes |
| GET | /api/sedes/{codigo}/disponibilidad | 200 capacidad, ocupados y libres; 404 si no existe |
| POST | /api/tickets/{placa}/salida | 200 minutos y monto; 404 sin ticket abierto (501 hasta resolver RN-3) |

## Servidor MCP en VS Code
`.mcp.json` (raiz) ya registra el servidor `parqueaya`. Con la app corriendo: chat en modo Agent,
envia un mensaje y luego `MCP: List Servers` > parqueaya > Start Server. Tras crear una tool,
reinicia la app y en `MCP: List Servers` usa Stop Server y luego Start Server.

## Postman
Importa `ParqueaYa.postman_collection.json`. Ejemplo de llamada MCP:
```
POST http://localhost:8080/mcp
Content-Type: application/json
{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"listar_sedes","arguments":{}}}
```
