# ADR-006 · Estudiante fijo mientras no hay inicio de sesión

**Estado:** Aceptada · Sprint 1 · Requisitos: RN-04, RNF-02

## Contexto

La profesora definió tres roles (estudiante, profesor y tutor) y que cada uno ve solo lo suyo. El inicio de sesión real quedó fuera del MVP, pero la regla de privacidad debía poder probarse desde el principio.

## Decisión

Mientras no haya autenticación, la API trabaja con un **estudiante fijo con id 1** (`ESTUDIANTE_PRUEBA_ID`). Los servicios igual verifican que la materia pertenezca a ese estudiante y responden **403** si no es así.

## Alternativas

- **Implementar inicio de sesión (Spring Security, JWT).** Descartada para el MVP: está fuera del alcance acordado y consumía un sprint.
- **Recibir el id del estudiante en cada petición.** Descartada: cualquiera podría pedir los datos de otro, que es justo lo que RN-04 prohíbe.

## Consecuencias

- La verificación de dueño ya existe en los servicios; con autenticación solo cambia de dónde sale el id.
- Los casos que necesitan dos usuarios distintos quedaron diferidos en la matriz (por ejemplo, CP-D5).
- La constante está repetida en varios servicios; al llegar el inicio de sesión debe reemplazarse por el usuario autenticado en un solo lugar.
