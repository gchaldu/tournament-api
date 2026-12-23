---
# id: el mismo id de su spec.
id: <id-de-la-spec>
---

# <Nombre de la funcionalidad>

## Trazabilidad

<!-- Una fila por cada escenario de la spec; el agente busca el test de cada escenario por su id en el @DisplayName, sin interpretar código; el Resultado sale de ejecutar los tests con ./mvnw test; si un escenario no tiene test, su fila falla aunque los demás tests pasen; el agente no escribe el test que falta ni corrige nada de lo que encuentra: solo avisa. -->
| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | <Clase y método del test, o Sin test> | <Pasa o Falla> |

## Veredicto

<!-- Cumple la spec solo si todas las filas pasan; si no, Pendiente; lo escribe el agente con /verify; quien aprueba la verificación mueve la carpeta de la spec a sdd/archive/. -->
<Cumple la spec o Pendiente.>
