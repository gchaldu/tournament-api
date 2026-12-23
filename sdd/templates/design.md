---
# id: el mismo id de su spec.
id: <id-de-la-spec>
# status: draft mientras escribimos el design; approved cuando lo aprobamos.
status: draft
---

# <Nombre de la funcionalidad>

## Resumen

<!-- Cómo vamos a construir lo que pide la spec, en dos o tres líneas, con las clases que intervienen y en qué orden, para leer el design de un vistazo. Lo propone el agente y lo decide quien aprueba el design.-->
<Cómo vamos a construir lo que pide la spec, con las clases que intervienen y su orden.>

## Endpoints

<!-- Una fila por endpoint, con los records de entrada y salida. El status de cada respuesta queda en los escenarios de la spec. Lo propone el agente y lo decide quien aprueba el design. Si no hay nada, escribí: - Sin elementos. -->
| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| <Método HTTP.> | <Ruta.> | <Record de entrada.> | <Record de salida.> |

## Modelo de datos

<!-- Las tablas y columnas que se crean o cambian, y el nombre de la migración. Lo propone el agente y lo decide quien aprueba el design. Si no hay nada, escribí: - Sin elementos. -->
- **Tabla:** <Tabla que se crea o cambia.>
  - **Columnas:** <Columnas que se crean o cambian.>
- **Migración:** <Nombre de la migración.>

## Clases por capa

<!-- Las clases que esta spec crea o modifica, incluida la entidad, agrupadas por subpaquete. Las reglas de paquetes y capas quedan en la constitución. Lo propone el agente y lo decide quien aprueba el design.-->
### <Subpaquete>

- <Clase que esta spec crea o modifica.>

## Alternativas

<!-- Una viñeta por cada decisión de esta spec que se puede resolver de más de una forma, con la opción elegida, las descartadas y el motivo. Lo propone el agente y lo decide quien aprueba el design. Si no hay nada, escribí: - Sin elementos. -->
- **Decisión:** <Decisión que se puede resolver de más de una forma.>
  - **Opción elegida:** <Opción elegida.>
  - **Opciones descartadas:** <Opciones descartadas.>
  - **Motivo:** <Motivo de la elección.>
