# ADR-004 · Contrato primero (OpenAPI)

**Estado:** Aceptada · Sprint 1

## Contexto

Backend escribe los endpoints y Calidad escribe los casos de prueba al mismo tiempo. Si Calidad espera al código, las pruebas llegan tarde; si cada uno supone las rutas y los mensajes, no coinciden.

## Decisión

Se escribe primero el **contrato OpenAPI** (`src/main/resources/openapi.yaml`) y después el código. El contrato es la **fuente de verdad** de rutas, datos y mensajes de error. Va versionado con el producto: 0.3.0 al cierre del Sprint 3 y 1.0.0 en la release.

## Alternativas

- **Código primero y documentar al final.** Descartada: Calidad no podía preparar los casos en paralelo.
- **Generar el contrato desde el código (springdoc).** Descartada: el contrato dejaría de ser un acuerdo previo del equipo.

## Consecuencias

- La matriz de pruebas toma los resultados esperados del contrato; Calidad trabajó en paralelo con Backend.
- Los errores tienen un formato único: `{"error": "mensaje"}` con 400, 403 o 404.
- Cada cambio de comportamiento exige actualizar el contrato en el mismo PR (por ejemplo, la versión 1.0.0 documentó que `diasParaCierre` puede ser negativo).
