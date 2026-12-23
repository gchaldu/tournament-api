---
description: Construye la próxima tarea sin tildar de una spec.
agent: build
---

OBJETIVO
Construí la primera tarea sin tildar de `sdd/in-progress/$ARGUMENTS/tasks.md`.

CONTEXTO
- Las tareas `sdd/in-progress/$ARGUMENTS/tasks.md`.
- La spec `sdd/in-progress/$ARGUMENTS/spec.md`.
- El design `sdd/in-progress/$ARGUMENTS/design.md`.
- La última entrada de `sdd/in-progress/$ARGUMENTS/progress.md`, si existe.
- Las skills de `.agents/skills/` que indica la línea `Skills:` de la tarea.

DECISIONES
- Si `$ARGUMENTS` está vacío, frená y avisá.
- Si `sdd/in-progress/$ARGUMENTS/tasks.md` no está en `status: approved`, frená y avisá.
- Si no queda ninguna tarea sin tildar, frená y avisá.
- Si `sdd/in-progress/$ARGUMENTS/progress.md` no existe, crealo con la plantilla `sdd/templates/progress.md`.
- Tildá la tarea solo si el script de verificación de `AGENTS.md` da verde.
- Si la tarea se traba, no la tildes y la entrada de `sdd/in-progress/$ARGUMENTS/progress.md` lleva la línea `Bloqueo`.
- No commitees: el commit lo hacemos nosotros.

LÍMITES
- Tocá únicamente el código y los tests de la tarea, la casilla de la tarea en `sdd/in-progress/$ARGUMENTS/tasks.md` y `sdd/in-progress/$ARGUMENTS/progress.md`.

SI FALTA ALGO
Si a la spec o al design les falta algo para construir la tarea, frená y avisá: lo que falta se resuelve en la spec o en el design.

VERIFICACIÓN
Mostrá la salida del script de verificación, la entrada que escribiste en `sdd/in-progress/$ARGUMENTS/progress.md` y `git status`.
