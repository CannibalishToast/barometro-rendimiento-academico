# Métricas de cierre · Barómetro de Rendimiento Académico

Jira: SCRUM-89 ([TT-15]). Corte de los datos: 8 de diciembre de 2026, antes del Sprint 4 (cierre).

Fuentes: Jira (proyecto SCRUM, ítems SCRUM-5 a SCRUM-87), GitHub (`CannibalishToast/barometro-rendimiento-academico`, PR cerrados) y `docs/matriz-pruebas.md` en `develop`.

## Resumen

| Métrica | Valor del equipo |
|---|---|
| Ítems P0 Hechos / planeados | **5 / 5** (RF-01 a RF-05, prioridad Highest) |
| Historias Hechas / planeadas | **16 / 16** (8 RF, 4 RN y 4 RNF) |
| Ítems de Jira en Finalizado | **83 / 83** (5 épicas, 16 historias, 13 tareas y 49 subtareas) |
| CA verificados / total | **44 / 44** con evidencia; 41 con un caso propio en la matriz (ver detalle) |
| Casos de prueba | **72** ejecutables y 2 diferidos en la matriz (CP) y **143** pruebas automatizadas en verde |
| Sprints ejecutados | **3** de desarrollo + 1 de cierre (ver detalle) |
| PR fusionados | **42**: 36 en `develop` y 6 en `main` (al 9 de diciembre de 2026) |
| Comentarios en Jira por rol | Datos y Calidad 23 · Producto e Integración 14 · Backend 5 (total 42) |

## Ítems P0

Los P0 son las historias con prioridad Highest: RF-01, RF-02, RF-03, RF-04 y RF-05. Las cinco están en Finalizado. Además se entregaron las P1 y P2: RF-06 y RF-07 (High) y RF-08 (Medium).

## Criterios de aceptación

Los RF tienen 44 CA en Jira:

| RF | CA | Con caso en la matriz |
|---|---|---|
| RF-01 | 4 | 4 |
| RF-02 | 6 | 6 |
| RF-03 | 5 | 5 |
| RF-04 | 7 | 5 |
| RF-05 | 8 | 8 |
| RF-06 | 5 | 5 |
| RF-07 | 4 | 4 |
| RF-08 | 5 | 4 |
| **Total** | **44** | **41** |

Los tres CA sin un caso propio en la tabla sí tienen evidencia:

- **CA-04.6** (validaciones en el backend): todos los casos se ejecutan directamente contra la API, sin interfaz (RNF-04), y las validaciones están cubiertas por las pruebas automatizadas.
- **CA-04.7** (indicar qué falta y reevaluar al completar): lo cubren CP-15 (indica el corte y el porcentaje que faltan) y CP-18 (pasa de incompleta a completa al registrar la nota).
- **CA-08.5** (sin inventar fórmulas): está en la nota de la sección de RF-08 de la matriz; los valores esperados se calcularon a mano con el documento de la fórmula.

Acción sugerida: etiquetar esos casos con CA-04.6, CA-04.7 y CA-08.5 en la matriz.

## Sprints

| Sprint | Fechas | Objetivo | ¿Se cumplió? |
|---|---|---|---|
| 1 · Planear y diseñar | 16/10 al 30/10 | Base técnica (repositorio, ramas, Jira, contrato, modelo, matriz) y funcionalidades iniciales de materias y notas | **Parcial.** La base técnica quedó; RF-01 y RF-02 pasaron al Sprint 2. |
| 2 · Lo básico | 04/11 al 13/11 | P0 de RF-01 a RF-05 | **Parcial, con alcance redefinido.** RF-01, RF-02 y RF-04 (con RN-04) quedaron; RF-03 y RF-05 pasaron al Sprint 3 porque la fórmula de riesgo no estaba definida. |
| 3 · El resto | 23/11 al 27/11 | Riesgo, pronóstico, alertas, tutorías, historial y evolución | **Sí.** Se definió la fórmula (TT-13) y se hicieron RF-03, RF-05, RN-02, RF-06, RF-07 y RF-08. |
| 4 · Cierre | 08/12 al 09/12 | Release v1.0.0, entrega, métricas, postmortem, sustentación y cierre administrativo | En curso. |

## Pull requests

42 PR fusionados (de 44 cerrados), contados el 9 de diciembre de 2026, después de la release:

- **`develop`: 36.** Uno por subtarea, con el ID de Jira en la rama.
- **`main`: 6.** Tres vienen de `develop` (#16, #17 y #41, la release v1.0.0); tres se unieron directamente desde una rama feature (#3, #26 y #33), lo que se salta la política de ramas.
- Por autor: Datos y Calidad 18, Backend 16 y Producto e Integración 8 (el PO revisa y une los PR de los demás; sus 8 son la documentación de cierre y la release).

## Dailies

Los reportes del equipo se hacen los lunes, miércoles y viernes. En Jira quedaron 42 comentarios en los ítems de los Sprints 1 a 3:

| Rol | Integrante | Comentarios |
|---|---|---|
| Datos y Calidad | Sebastián Salazar | 23 |
| Producto e Integración | Daniel Cuartas | 14 |
| Backend | Andrés Castrillón | 5 |

## Dato del proyecto: anticipación de las alertas

El objetivo es avisar 14 días antes del cierre del corte. El sistema guarda en cada alerta los días para el cierre (RNF-01), pero sin usuarios reales no hay datos medidos todavía: queda como métrica a recoger cuando se use con estudiantes.
