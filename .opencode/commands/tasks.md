---
description: Crea las tareas de un design aprobado, en borrador.
agent: build
---

OBJETIVO
Creá las tareas de la spec $ARGUMENTS en `sdd/in-progress/$ARGUMENTS/tasks.md`.

CONTEXTO
- La plantilla `sdd/templates/tasks.md`.
- La spec `sdd/in-progress/$ARGUMENTS/spec.md`.
- El design `sdd/in-progress/$ARGUMENTS/design.md`.
- Las skills de `.agents/skills/`, para completar la línea `Skills:` de cada tarea; cada skill se elige por su `description`.

DECISIONES
- Si `$ARGUMENTS` está vacío, frená y avisá.
- Si el design no está en `status: approved`, frená y avisá.
- Si `sdd/in-progress/$ARGUMENTS/tasks.md` ya existe, frená y avisá.
- Las tareas quedan en `status: draft`; `approved` lo pone quien aprueba las tareas.

LÍMITES
- Creá únicamente `sdd/in-progress/$ARGUMENTS/tasks.md`.

SI FALTA ALGO
Si el design no alcanza para armar las tareas, frená y avisá: lo que falta se resuelve en el design.

VERIFICACIÓN
Mostrá las tareas completas con los números de línea.
