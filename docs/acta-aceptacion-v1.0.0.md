# Acta de aceptación · Barómetro de Rendimiento Académico v1.0.0

Jira: SCRUM-106 (historia SCRUM-93, [CIERRE-01]).

| Campo | Valor |
|---|---|
| Producto | Barómetro de Rendimiento Académico (API REST) |
| Versión revisada | v1.0.0, rama `develop` antes de pasar a `main` |
| Equipo | EQUIPO-5 · Proyecto de Desarrollo de Software, UAM |
| Valida | Daniel Cuartas, Product Owner (Producto e Integración) |
| Fecha de revisión | 8 de diciembre de 2026 |

## Evidencia revisada

- **Pruebas automatizadas:** `.\mvnw.cmd test` en `develop` con Java 21: **143 pruebas, 0 fallos, BUILD SUCCESS** (8/12/2026).
- **Matriz de pruebas:** [`docs/matriz-pruebas.md`](matriz-pruebas.md), 72 casos ejecutables (CP) y 2 diferidos (CP-D5 y CP-D6).
- **Regresión manual con Postman:** [`docs/pruebas/`](pruebas/), a cargo de Calidad en SCRUM-94: 71 requests y 279/279 verificaciones sin fallos sobre `develop` (detalle en la [matriz de pruebas](matriz-pruebas.md)).
- **Jira:** las 16 historias del MVP en Finalizado, con sus subtareas de Backend, Datos y Calidad.

## Requisitos funcionales

| RF | Requisito | CA | Evidencia (casos de la matriz) | Resultado |
|---|---|---|---|---|
| RF-01 | Registrar materias con docente, horario y salón | 4/4 | CA-01.1 CP-12 · CA-01.2 CP-13, 21–23 · CA-01.3 CP-14, 25 · CA-01.4 CP-13, 21–24 | ✅ Aceptado |
| RF-02 | Registrar notas por corte | 6/6 | CA-02.1 CP-01 · CA-02.2 CP-02, 03, 05–07 · CA-02.3 CP-02, 03, 05–08, 26 · CA-02.4 CP-01, 29 · CA-02.5 CP-10, 11 · CA-02.6 CP-04, 27, 28, 30 | ✅ Aceptado |
| RF-03 | Estado de riesgo de cada materia | 5/5 | CA-03.1 a 03.3 CP-31 a CP-42 · CA-03.4 CP-43, 44 · CA-03.5 CP-45 | ✅ Aceptado |
| RF-04 | Información incompleta, sin alertas incorrectas | 7/7 | CA-04.1, 04.2, 04.4, 04.5 CP-15, 16 · CA-04.3 CP-17, 18 · CA-04.6 todos los casos van directo contra la API · CA-04.7 CP-15 y CP-18 | ✅ Aceptado |
| RF-05 | Pronóstico general y alertas de riesgo | 8/8 | CA-05.1 CP-46, 53 · CA-05.2 CP-47, 48, 50, 53 · CA-05.3 CP-49, 50 · CA-05.4 a 05.6 y 05.8 CP-49 · CA-05.7 CP-52 | ✅ Aceptado con observación 1 |
| RF-06 | Solicitar tutorías | 5/5 | CA-06.1 CP-54, 55 · CA-06.2 CP-54 · CA-06.3 CP-56–58 · CA-06.4 CP-54, 55 · CA-06.5 CP-56–60 | ✅ Aceptado con observación 2 |
| RF-07 | Historial y estado de tutorías | 4/4 | CA-07.1 CP-61 · CA-07.2 CP-61–64 · CA-07.3 CP-66 · CA-07.4 CP-65 | ✅ Aceptado |
| RF-08 | Evolución del promedio por corte | 5/5 | CA-08.1, 08.2 CP-67 · CA-08.3 CP-67–69 · CA-08.4 CP-70, 71 · CA-08.5 nota de la sección RF-08 (esperados calculados con la fórmula del documento) | ✅ Aceptado |
| **Total** | | **44/44** | | **8/8 aceptados** |

## Reglas de negocio y requisitos no funcionales

| Código | Requisito | Evidencia | Resultado |
|---|---|---|---|
| RN-01 | No generar alertas con información incompleta | CP-43, CP-44, CP-52 | ✅ Aceptado |
| RN-02 | Toda alerta ofrece pedir tutoría | CP-49, CP-55, CP-59 | ✅ Aceptado |
| RN-03 | Aviso de que no es la fuente oficial de notas | CP-19, CP-45, CP-49 | ✅ Aceptado |
| RN-04 | Cada rol accede solo a lo suyo | CP-66 y respuestas 403 de las pruebas automatizadas | ✅ Aceptado con observación 3 |
| RNF-01 | Trazabilidad de alertas: fecha, corte y días al cierre | CP-49 (fecha de generación, corte, fecha de cierre y días) | ✅ Aceptado con observación 1 |
| RNF-02 | Privacidad de la información | CP-66 | ✅ Aceptado con observación 3 |
| RNF-03 | No calcular riesgo si faltan datos | CP-18, CP-43, CP-44 | ✅ Aceptado |
| RNF-04 | Validaciones críticas en el backend | Todos los casos se ejecutan directo contra la API ([ADR-005](adr/ADR-005-validaciones-en-backend.md)) | ✅ Aceptado |

## Observaciones y problemas conocidos aceptados

1. **Alertas de un corte ya cerrado con `diasParaCierre` negativo.** Como el corte 3 cerró el 28/11/2026, una alerta generada hoy para ese corte sale con días negativos. La alerta es correcta (la materia está en riesgo). **Decisión del PO:** se acepta así en v1.0.0, se declara en las [release notes](release-notes-v1.0.0.md) y queda en el backlog pendiente.
2. **CA-06.2 ajustado al contrato.** El criterio original pedía registrar asesor y fecha de la tutoría; se decidió seguir el contrato, que no tiene asesor y guarda solo la fecha de solicitud. El criterio ya se corrigió en Jira (SCRUM-23, dentro de SCRUM-91).
3. **Casos con dos usuarios diferidos.** CP-D5 y CP-D6 necesitan autenticación, que está fuera del MVP. La regla se verifica con el estudiante fijo y las respuestas 403.

## Decisión

Con base en la evidencia anterior, el Product Owner **acepta el MVP v1.0.0** del Barómetro de Rendimiento Académico, con las tres observaciones registradas, y autoriza pasar `develop` a `main` y etiquetar la versión `v1.0.0`. Calidad confirmó la regresión manual (SCRUM-94) sin fallos.

| | |
|---|---|
| **Firma del Product Owner** | Firmado |
| **Nombre** | Daniel Cuartas |
| **Fecha** | 9 / 12 / 2026 |
