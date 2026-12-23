---
description: Crea el design de una spec aprobada, en borrador.
agent: build
---

OBJETIVO
Creá el design de la spec $ARGUMENTS en `sdd/in-progress/$ARGUMENTS/design.md`.

CONTEXTO
- La plantilla `sdd/templates/design.md`.
- La spec `sdd/in-progress/$ARGUMENTS/spec.md`.

DECISIONES
- Si `$ARGUMENTS` está vacío, frená y avisá.
- Si la spec no está en `status: approved`, frená y avisá.
- Si `sdd/in-progress/$ARGUMENTS/design.md` ya existe, frená y avisá.
- Si el design necesita algo que va en contra de `docs/constitution.md`, frená y avisá: lo decidimos nosotros y, si cambia una regla, va un ADR.
- El design queda en `status: draft`; `approved` lo pone quien aprueba el design.

LÍMITES
- Creá únicamente `sdd/in-progress/$ARGUMENTS/design.md`.

SI FALTA ALGO
Si la spec no alcanza para decidir algo del design, frená y avisá: lo que falta se resuelve en la spec.

VERIFICACIÓN
Mostrá el design completo con los números de línea.
