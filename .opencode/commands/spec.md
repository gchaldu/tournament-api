---
description: Crea la spec de una funcionalidad nueva, en borrador.
agent: build
---

OBJETIVO
Creá la spec $1 en `sdd/in-progress/$1/spec.md`, a partir de lo que pedimos.

CONTEXTO
- La plantilla `sdd/templates/spec.md`.
- Lo que pedimos: $2
- Las specs de `sdd/archive/`, para saber si hay una de la misma feature y completar `related`.

DECISIONES
- Si `$1` o `$2` están vacíos, frená y avisá.
- Si la carpeta `sdd/in-progress/$1/` ya existe, frená y avisá.
- La spec queda en `status: draft`; `approved` lo pone quien aprueba la spec.

LÍMITES
- Creá únicamente `sdd/in-progress/$1/spec.md`.

SI FALTA ALGO
Lo que la descripción no define va a **Preguntas abiertas** de la spec, como pregunta, con la respuesta pendiente.

VERIFICACIÓN
Mostrá la spec completa con los números de línea.