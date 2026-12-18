package com.pe.parqueaya;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pe.parqueaya.application.service.ParqueoService;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpController;
import com.pe.parqueaya.infrastructure.adapter.in.mcp.McpTool;
import com.pe.parqueaya.infrastructure.adapter.out.persistence.InMemoryParqueoRepository;

/**
 * Validador del taller ParqueaYa: 4 requerimientos x 5 puntos. Revisa archivos y clases por su nombre
 * exacto, con reflexion y sin arrancar la aplicacion. Ejecutar: mvn -q test -Dtest=Validador
 */
class Validador {

    private static final String PKG = "com.pe.parqueaya.";
    private static final String TOOLS = PKG + "infrastructure.adapter.in.mcp.tools.";
    private static final Path RAIZ = Path.of("").toAbsolutePath();
    private static final String INSTRUCCIONES = ".github/copilot-instructions.md";
    private static final String PRUEBAS = ".github/instructions/tests.instructions.md";
    private static final String SKILL = ".github/skills/reporte-ocupacion/";
    private static final String AGENTE = ".github/agents/consulta-ocupacion.agent.md";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Clock RELOJ = Clock.fixed(
            LocalDateTime.parse("2026-12-10T10:30:00").toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private int total;

    @FunctionalInterface
    interface Chequeo {
        String revisar() throws Exception;
    }

    private void check(String id, String desc, int pts, Chequeo chequeo) {
        String fallo;
        try {
            fallo = chequeo.revisar();
        } catch (Throwable t) {
            Throwable causa = t instanceof InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            fallo = causa instanceof NoSuchFileException ? "falta el archivo " + causa.getMessage()
                    : causa instanceof ClassNotFoundException ? "falta la clase " + causa.getMessage()
                    : causa.getClass().getSimpleName() + ": " + causa.getMessage();
        }
        if (fallo == null) {
            total += pts;
            System.out.printf("  [OK] %-6s %-60s +%d%n", id, desc, pts);
        } else {
            System.out.printf("  [--] %-6s %-60s  0  (%s)%n", id, desc, fallo);
        }
    }

    @Test
    void validar() {
        System.out.println("== Validador ParqueaYa ==");
        rn1();
        rn2();
        rn3();
        rn4();
        System.out.printf("%nPUNTAJE: %d / 20%n", total);
    }

    // ---------------------------------------------------------------- RN-1
    private void rn1() {
        System.out.println("RN-1 Instrucciones del repositorio (5 pts)");
        check("RN-1a", "copilot-instructions.md con 3 o mas reglas (- ...)", 1, () -> {
            long reglas = vinetas(leer(INSTRUCCIONES));
            return reglas >= 3 ? null : "tiene " + reglas + " reglas en vinetas; se piden 3 o mas";
        });
        check("RN-1b", "las reglas mencionan hexagonal y McpTool", 1, () -> {
            String t = leer(INSTRUCCIONES).toLowerCase(Locale.ROOT);
            if (!t.contains("hexagonal")) {
                return "no menciona la arquitectura hexagonal";
            }
            return t.contains("mcptool") ? null : "no dice como se crea una tool (McpTool)";
        });
        check("RN-1c", "tests.instructions.md con applyTo: '**/*Test.java'", 1, () -> {
            Object applyTo = frontmatter(leer(PRUEBAS)).get("applyTo");
            return "**/*Test.java".equals(applyTo) ? null : "applyTo es " + applyTo + "; se espera **/*Test.java";
        });
        check("RN-1d", "tests.instructions.md con 2 o mas reglas de pruebas", 1, () -> {
            long reglas = vinetas(cuerpo(leer(PRUEBAS)));
            return reglas >= 2 ? null : "tiene " + reglas + " reglas en vinetas; se piden 2 o mas";
        });
        check("RN-1e", "domain sin imports de Spring ni Jakarta", 1, () -> {
            List<String> malos = new ArrayList<>();
            try (Stream<Path> s = Files.walk(RAIZ.resolve("src/main/java/com/pe/parqueaya/domain"))) {
                for (Path p : s.filter(x -> x.toString().endsWith(".java")).toList()) {
                    String c = Files.readString(p);
                    if (c.contains("org.springframework") || c.contains("jakarta.")) {
                        malos.add(p.getFileName().toString());
                    }
                }
            }
            return malos.isEmpty() ? null : "importan framework: " + malos;
        });
    }

    // ---------------------------------------------------------------- RN-2
    private void rn2() {
        System.out.println("RN-2 Tool MCP consultar_disponibilidad (5 pts)");
        check("RN-2a", "ConsultarDisponibilidadTool: @Component e implementa McpTool", 1,
                () -> esTool("ConsultarDisponibilidadTool"));
        check("RN-2b", "nombre consultar_disponibilidad y soloLectura true", 1, () -> {
            McpTool t = tool("ConsultarDisponibilidadTool");
            if (!"consultar_disponibilidad".equals(t.nombre())) {
                return "nombre() devuelve " + t.nombre();
            }
            return t.soloLectura() ? null : "soloLectura() debe ser true: la tool solo consulta";
        });
        check("RN-2c", "esquema con sede obligatoria", 1, () -> requerido(tool("ConsultarDisponibilidadTool"), "sede"));
        check("RN-2d", "LIMA-CENTRO -> capacidad 50, ocupados 3, libres 47", 1, () -> {
            JsonNode r = llamar(tool("ConsultarDisponibilidadTool"), "{\"sede\":\"LIMA-CENTRO\"}");
            if (r.path("isError").asBoolean()) {
                return "isError true: " + texto(r);
            }
            JsonNode d = JSON.readTree(texto(r));
            boolean ok = d.path("capacidad").asInt() == 50 && d.path("ocupados").asInt() == 3 && d.path("libres").asInt() == 47;
            return ok ? null : "devuelve " + d;
        });
        check("RN-2e", "sede inexistente -> isError true con mensaje", 1, () -> {
            JsonNode r = llamar(tool("ConsultarDisponibilidadTool"), "{\"sede\":\"NO-EXISTE\"}");
            return r.path("isError").asBoolean() && !texto(r).isBlank() ? null : "se esperaba isError true; llego " + r;
        });
    }

    // ---------------------------------------------------------------- RN-3
    private void rn3() {
        System.out.println("RN-3 Tarifa y tool registrar_salida (5 pts)");
        check("RN-3a", "15 min -> 0.00 y 16 min -> 4.00 (cortesia)", 1, () -> tarifa(15, "0.00", 16, "4.00"));
        check("RN-3b", "61 min -> 8.00 y 130 min -> 12.00 (hora o fraccion)", 1, () -> tarifa(61, "8.00", 130, "12.00"));
        check("RN-3c", "600 min -> 30.00 y 1440 min -> 30.00 (tope)", 1, () -> tarifa(600, "30.00", 1440, "30.00"));
        check("RN-3d", "RegistrarSalidaTool: registrar_salida, escritura, placa", 1, () -> {
            String fallo = esTool("RegistrarSalidaTool");
            if (fallo != null) {
                return fallo;
            }
            McpTool t = tool("RegistrarSalidaTool");
            if (!"registrar_salida".equals(t.nombre())) {
                return "nombre() devuelve " + t.nombre();
            }
            if (t.soloLectura()) {
                return "soloLectura() debe ser false: la tool cierra el ticket";
            }
            return requerido(t, "placa");
        });
        check("RN-3e", "ABC-123 -> 130 min y 12.00; repetirla -> isError", 1, () -> {
            McpTool t = tool("RegistrarSalidaTool");
            JsonNode r = llamar(t, "{\"placa\":\"ABC-123\"}");
            if (r.path("isError").asBoolean()) {
                return "isError true: " + texto(r);
            }
            JsonNode d = JSON.readTree(texto(r));
            if (d.path("minutos").asLong() != 130 || d.path("monto").decimalValue().compareTo(new BigDecimal("12.00")) != 0) {
                return "devuelve " + d + "; se espera minutos 130 y monto 12.00";
            }
            return llamar(t, "{\"placa\":\"ABC-123\"}").path("isError").asBoolean()
                    ? null : "la segunda salida de ABC-123 debe dar isError true";
        });
    }

    // ---------------------------------------------------------------- RN-4
    private void rn4() {
        System.out.println("RN-4 Skill reporte-ocupacion y agente consulta-ocupacion (5 pts)");
        check("RN-4a", "SKILL.md: name = carpeta y description con 'Usar cuando'", 1, () -> {
            Map<String, Object> fm = frontmatter(leer(SKILL + "SKILL.md"));
            if (!"reporte-ocupacion".equals(fm.get("name"))) {
                return "name es " + fm.get("name") + "; debe ser reporte-ocupacion, igual que la carpeta";
            }
            String d = String.valueOf(fm.get("description")).toLowerCase(Locale.ROOT);
            return d.contains("usar cuando") ? null : "description no dice cuando usarlo (Usar cuando ...)";
        });
        check("RN-4b", "metadata.version con formato x.y.z", 1, () -> {
            Object meta = frontmatter(leer(SKILL + "SKILL.md")).get("metadata");
            Object v = meta instanceof Map<?, ?> m ? m.get("version") : null;
            return v != null && String.valueOf(v).matches("\\d+\\.\\d+\\.\\d+") ? null : "metadata.version es " + v;
        });
        check("RN-4c", "usa consultar_disponibilidad y enlaza plantilla-reporte.md", 1, () -> {
            String c = cuerpo(leer(SKILL + "SKILL.md"));
            if (!c.contains("consultar_disponibilidad")) {
                return "el procedimiento no nombra la tool consultar_disponibilidad";
            }
            if (!c.contains("plantilla-reporte.md")) {
                return "no enlaza plantilla-reporte.md";
            }
            leer(SKILL + "plantilla-reporte.md");
            return null;
        });
        check("RN-4d", "agente con la tool parqueaya/consultar_disponibilidad", 1, () -> {
            List<String> tools = herramientas(leer(AGENTE));
            return tools.contains("parqueaya/consultar_disponibilidad") ? null
                    : "tools no incluye parqueaya/consultar_disponibilidad: " + tools;
        });
        check("RN-4e", "el agente no puede registrar salidas", 1, () -> {
            List<String> tools = herramientas(leer(AGENTE));
            if (tools.isEmpty()) {
                return "el agente no declara tools: tendria todas, incluida registrar_salida";
            }
            for (String t : tools) {
                if (t.contains("registrar_salida") || t.equals("parqueaya") || t.equals("*") || t.endsWith("/*")) {
                    return "tools incluye " + t + ": podria registrar salidas";
                }
            }
            return null;
        });
    }

    // ---------------------------------------------------------------- utilidades
    private static String leer(String rel) throws Exception {
        Path p = RAIZ.resolve(rel);
        if (!Files.exists(p)) {
            throw new NoSuchFileException(rel);
        }
        return Files.readString(p).replace("\r\n", "\n");
    }

    private static long vinetas(String texto) {
        return texto.lines().filter(l -> l.trim().startsWith("- ")).count();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> frontmatter(String texto) {
        if (!texto.startsWith("---\n")) {
            return Map.of();
        }
        int fin = texto.indexOf("\n---", 4);
        Object y = fin < 0 ? null : new Yaml().load(texto.substring(4, fin));
        return y instanceof Map ? (Map<String, Object>) y : Map.of();
    }

    private static String cuerpo(String texto) {
        if (!texto.startsWith("---\n")) {
            return texto;
        }
        int fin = texto.indexOf("\n---", 4);
        return fin < 0 ? texto : texto.substring(fin + 4);
    }

    private static List<String> herramientas(String agente) {
        Object tools = frontmatter(agente).get("tools");
        return tools instanceof List<?> l ? l.stream().map(String::valueOf).map(String::trim).toList() : List.of();
    }

    private static String esTool(String clase) throws Exception {
        Class<?> c = Class.forName(TOOLS + clase);
        if (!McpTool.class.isAssignableFrom(c)) {
            return "no implementa McpTool";
        }
        return c.isAnnotationPresent(Component.class) ? null : "falta @Component: sin ella el servidor no la publica";
    }

    private static McpTool tool(String clase) throws Exception {
        ParqueoService servicio = new ParqueoService(new InMemoryParqueoRepository(), RELOJ);
        Constructor<?> k = Class.forName(TOOLS + clase).getDeclaredConstructors()[0];
        k.setAccessible(true);
        Object[] args = Arrays.stream(k.getParameterTypes())
                .map(p -> p.isInstance(servicio) ? servicio : p == ObjectMapper.class ? JSON : null)
                .toArray();
        return (McpTool) k.newInstance(args);
    }

    private static JsonNode llamar(McpTool tool, String argumentos) throws Exception {
        McpController mcp = new McpController(List.of(tool), JSON);
        JsonNode peticion = JSON.readTree("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/call\",\"params\":{\"name\":\""
                + tool.nombre() + "\",\"arguments\":" + argumentos + "}}");
        JsonNode r = JSON.valueToTree(mcp.recibir(peticion, null).getBody());
        if (r.has("error")) {
            throw new IllegalStateException(r.path("error").path("message").asText());
        }
        return r.path("result");
    }

    private static String texto(JsonNode resultado) {
        return resultado.path("content").path(0).path("text").asText();
    }

    private static String requerido(McpTool tool, String campo) {
        JsonNode e = JSON.valueToTree(tool.esquemaEntrada());
        if (!e.path("properties").has(campo)) {
            return "properties no tiene " + campo;
        }
        for (JsonNode r : e.path("required")) {
            if (campo.equals(r.asText())) {
                return null;
            }
        }
        return "required no incluye " + campo;
    }

    private static String tarifa(long m1, String e1, long m2, String e2) throws Exception {
        Class<?> c = Class.forName(PKG + "domain.service.CalculadoraTarifa");
        Object calculadora = c.getDeclaredConstructor().newInstance();
        Method calcular = c.getMethod("calcular", long.class);
        for (Object[] caso : new Object[][]{{m1, e1}, {m2, e2}}) {
            BigDecimal r = (BigDecimal) calcular.invoke(calculadora, caso[0]);
            if (r == null || r.compareTo(new BigDecimal((String) caso[1])) != 0) {
                return caso[0] + " min -> " + r + "; se espera " + caso[1];
            }
        }
        return null;
    }
}
