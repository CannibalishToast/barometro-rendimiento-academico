# Registro de decisiones de arquitectura (ADR)

Jira: SCRUM-97.

Un ADR es un documento corto que explica una decisión de arquitectura: el contexto, lo que se decidió, las alternativas y sus consecuencias. Sirve para que el siguiente equipo entienda **por qué** el sistema es como es antes de cambiarlo.

Formato de cada ADR: Estado · Contexto · Decisión · Alternativas · Consecuencias.

| ADR | Decisión | Estado |
|---|---|---|
| [ADR-001](ADR-001-api-rest-sin-pantallas.md) | API REST sin pantallas | Aceptada |
| [ADR-002](ADR-002-capas-spring-boot.md) | Arquitectura en capas con Spring Boot | Aceptada |
| [ADR-003](ADR-003-datos-en-memoria.md) | Datos en memoria, sin base de datos | Aceptada |
| [ADR-004](ADR-004-contrato-primero.md) | Contrato primero (OpenAPI) | Aceptada |
| [ADR-005](ADR-005-validaciones-en-backend.md) | Validaciones críticas en el backend | Aceptada |
| [ADR-006](ADR-006-estudiante-fijo.md) | Estudiante fijo mientras no hay inicio de sesión | Aceptada |
| [ADR-007](ADR-007-reloj-inyectado.md) | Reloj inyectado | Aceptada |
| [ADR-008](ADR-008-tolerancia-en-vez-de-bigdecimal.md) | Tolerancia de 0.000001 en vez de BigDecimal | Aceptada |
| [ADR-009](ADR-009-formula-reglamento-uam.md) | Fórmula de riesgo según el reglamento de la UAM | Aceptada |

La vista general de la arquitectura está en el [diagrama C4](../arquitectura/c4.md).
