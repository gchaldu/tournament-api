---
# description: qué hace el comando, en una línea. OpenCode la muestra en la lista que aparece al escribir la barra.
description: <Qué hace el comando, en una línea.>
# agent: build si el comando crea o modifica archivos; plan si solo lee y responde. Sin agent, el comando usa el agente que tengamos elegido en la sesión.
agent: <build | plan>
---

<!-- Los comentarios explican cada parte y se borran al crear el comando, porque todo el cuerpo se envía al agente. -->

OBJETIVO
<!-- Qué produce el comando y en qué archivo, en una oración. Lo que escribimos después del nombre del comando llega en $ARGUMENTS (todo el texto) o en $1, $2 (por separado: cada uno toma una palabra y el último se lleva el resto del texto). -->
<Qué produce y en qué archivo.>

CONTEXTO
<!-- Qué lee el agente antes de empezar: la plantilla que completa y los documentos de los pasos anteriores. -->
- <Archivo que lee.>

DECISIONES
<!-- Las reglas fijas del comando que no están en la plantilla que completa. Ejemplo: el documento anterior tiene que estar approved; si no, frena y avisa. -->
- <Regla.>

LÍMITES
<!-- Los únicos archivos que el comando crea o modifica. -->
- <Límite.>

SI FALTA ALGO
<!-- Dónde deja lo que no puede decidir, o si frena y avisa. -->
<Dónde va lo que falta.>

VERIFICACIÓN
<!-- Qué muestra al terminar para que lo revisemos. -->
<Qué muestra al terminar.>