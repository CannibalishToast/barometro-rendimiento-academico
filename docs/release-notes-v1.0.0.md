# Release notes · Barómetro de Rendimiento Académico v1.0.0

Jira: SCRUM-99 (historia SCRUM-93, [CIERRE-01]).

| Campo | Contenido |
|---|---|
| **Versión y fecha** | v1.0.0 · 8 de diciembre de 2026 · etiqueta `v1.0.0` en `main` |
| **Incluye (ítems Hechos)** | RF-01 a RF-08, RN-01 a RN-04 y RNF-01 a RNF-04 (ver detalle) |
| **Fuera de esta versión** | Integración con intraUAM y UAM Virtual, notificaciones externas, pantallas, inicio de sesión real y base de datos |
| **Problemas conocidos** | Las alertas de un corte ya cerrado salen con `diasParaCierre` negativo (ver detalle) |
| **Cómo ejecutar** | Java 21 y `.\mvnw.cmd spring-boot:run` · ver el [README](../README.md) |
| **Responsable de la release** | Daniel Cuartas, Producto e Integración |

## Incluye

**P0 (prioridad Highest)**

- **RF-01** Registrar materias con docente, horario y salón.
- **RF-02** Registrar notas por corte en cada materia (escala 0.0 a 5.0, porcentajes del corte hasta 100%).
- **RF-03** Mostrar el estado de riesgo de cada materia: ☀️ Despejado, ⛅ Nublado o ⛈️ Tormenta, con la fórmula del reglamento de la UAM.
- **RF-04** Identificar información incompleta y evitar alertas incorrectas.
- **RF-05** Pronóstico general y alertas de riesgo para el corte en curso, con fecha, corte y días para el cierre.

**P1 y P2**

- **RF-06** Solicitar tutorías desde una alerta o directamente para una materia.
- **RF-07** Historial y estado de las tutorías, con filtro por estado.
- **RF-08** Evolución del promedio por corte.

**Reglas de negocio y requisitos no funcionales**

- **RN-01** No se generan alertas con información incompleta.
- **RN-02** Toda alerta incluye la opción de pedir tutoría.
- **RN-03** Toda respuesta de riesgo aclara que el sistema no es la fuente oficial de notas.
- **RN-04 · RNF-02** Cada estudiante accede solo a lo suyo (403 si la materia es de otro).
- **RNF-01** Trazabilidad de las alertas: fecha de generación, corte, fecha de cierre y días para el cierre.
- **RNF-03** No se calcula riesgo si faltan datos.
- **RNF-04** Las validaciones críticas se hacen en el backend.

**Calidad:** 143 pruebas automatizadas en verde y 72 casos ejecutables (más 2 diferidos) en la [matriz de pruebas](matriz-pruebas.md), con su [colección de Postman](pruebas/).

**Contrato:** `openapi.yaml` pasa de 0.3.0 a **1.0.0**. Respecto a 0.3.0 documenta las respuestas 400 por parámetros inválidos, el formato de las horas y que `diasParaCierre` puede ser negativo. No cambia ninguna ruta ni campo.

## Fuera de esta versión

- Integración con intraUAM y UAM Virtual: el estudiante ingresa sus notas a mano.
- Notificaciones externas (correo, push): las alertas se consultan en la API.
- Pantallas: el MVP se usa con Postman ([ADR-001](adr/ADR-001-api-rest-sin-pantallas.md)).
- Inicio de sesión real y roles de profesor y tutor: se usa el estudiante fijo con id 1 ([ADR-006](adr/ADR-006-estudiante-fijo.md)).
- Base de datos: los datos se guardan en memoria y se borran al reiniciar ([ADR-003](adr/ADR-003-datos-en-memoria.md)).
- Cambiar el estado de una tutoría: toda solicitud nace en SOLICITADA; CONFIRMADA, CANCELADA y REALIZADA solo aparecen en los datos de ejemplo.

El backlog pendiente priorizado está en el [README](../README.md#backlog-pendiente-priorizado).

## Problemas conocidos

1. **Alertas de un corte ya cerrado con `diasParaCierre` negativo.** El sistema calcula los días para el cierre con la fecha real. Como el corte 3 cerró el 28/11/2026, una alerta generada hoy para ese corte sale con días negativos. La alerta se sigue generando porque la materia sí está en riesgo. **Decisión del PO:** se deja así en v1.0.0 y queda en el backlog pendiente. Para demostrar alertas con días positivos se pueden cambiar las fechas de cierre (`barometro.calendario.cierre-corte-N`).
2. **Datos en memoria.** Todo lo registrado se pierde al reiniciar la aplicación; al arrancar vuelven a cargarse los datos de ejemplo.
3. **Casos de prueba diferidos.** Los casos que necesitan dos usuarios distintos (por ejemplo, CP-D5) quedan para cuando exista autenticación.

## Cómo ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

Requisito: Java 21. La API queda en `http://localhost:8080`. Instrucciones completas, configuración y pruebas en el [README](../README.md).
