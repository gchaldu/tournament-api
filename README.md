# Harness para Spring Boot

Plantilla del curso "Spring Boot + IA: Construye tu harness con agentes y SDD", de dev/talles. Trae el harness completo que construimos en el curso, sin el código ni las specs de ToolRent, para arrancar un proyecto nuevo.

## Qué trae

**Sirve tal cual:**

- Los comandos del SDD (`/spec`, `/design`, `/tasks`, `/apply` y `/verify`) y `/review`, en `.opencode/commands/`.
- El agente revisor, en `.opencode/agents/reviewer.md`.
- El plugin que ejecuta el script de verificación, en `.opencode/plugins/verify/`.
- Las plantillas del SDD, en `sdd/templates/`, y las de skills, comandos y ADRs, en `docs/templates/`.
- Las skills, en `.agents/skills/`. Sus ejemplos son de ToolRent; las reglas sirven para cualquier proyecto.
- Las reglas de `PMD`, en `config/pmd/ruleset.xml`, y el script de verificación, en `scripts/`.
- Las reglas de `ArchUnit`, en la carpeta `architecture` de los tests.
- El manejo de errores compartido, en `shared/error`.

**Se completa al arrancar:**

- El paquete base. La plantilla usa `com.example.app`.
- El Propósito de `docs/constitution.md` y la primera línea de `AGENTS.md`.

## Cómo arrancar un proyecto

1. Creá el repo a partir de esta plantilla.
2. Cambiá el paquete base `com.example.app` por el de tu proyecto: el `groupId` y el `artifactId` de `pom.xml`, las carpetas de `src/main/java` y `src/test/java`, y los textos de los tests de `architecture`. Buscá `com.example.app` en todo el proyecto para no dejar ninguno.
3. Completá el Propósito de `docs/constitution.md` y la primera línea de `AGENTS.md`.
4. Ejecutá `./scripts/verify.sh` en macOS y Linux, o `.\scripts\verify.ps1` en Windows. Necesita Docker corriendo.
5. Arrancá la primera feature con `/spec`.

Cuando exista la primera feature, borrá `src/test/resources/archunit.properties`. Mientras el proyecto no tiene features, ese archivo evita que las reglas de `ArchUnit` fallen por no encontrar clases.
