---
name: reporte-ocupacion
description: 'Usar cuando pidan ocupacion o espacios libres.'
metadata:
  version: '1.0.0'
---

# Reporte de ocupación de ParqueaYa

## Procedimiento
1. Consulta `parqueaya/listar_sedes` para obtener los códigos de las sedes.
2. Llama a `parqueaya/consultar_disponibilidad` para cada sede.
3. Calcula la ocupación como `ocupados * 100 / capacidad` y exprésala como porcentaje con dos decimales.
4. Marca la sede con `ALERTA` si quedan menos de 5 espacios libres; en caso contrario, indica `Normal`.
5. Completa la plantilla de [plantilla-reporte.md](./plantilla-reporte.md) con los resultados para `reportes/ocupacion.md`. Si no tienes permiso para escribir archivos, entrega el contenido completo listo para guardar en esa ruta.

## Límites
- La consulta es de solo lectura.
- Nunca llames a `parqueaya/registrar_salida` ni a otra operación que modifique datos.
