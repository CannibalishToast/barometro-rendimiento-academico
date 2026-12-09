# ADR-002 · Arquitectura en capas con Spring Boot

**Estado:** Aceptada · Sprint 1

## Contexto

Tres personas trabajan en paralelo sobre el mismo repositorio y cada una es dueña de una parte: Backend del contrato y la lógica, Datos del modelo y los repositorios. Hacía falta una estructura que separara esas responsabilidades para que los PR no chocaran.

## Decisión

Java 21 con **Spring Boot 3.5** y Maven Wrapper, en el paquete `co.edu.autonoma.barometro`, organizado en capas:

| Capa | Responsabilidad | Dueño |
|---|---|---|
| `controller` | Endpoints HTTP, sin reglas de negocio | Backend |
| `service` | Reglas de negocio | Backend |
| `repository` | Guardar en memoria, sin validar | Datos |
| `model` | Entidades del dominio | Datos |
| `dto` | Entradas y salidas, con validaciones | Backend |
| `exception` | Manejador central de errores | Backend |
| `config` | Configuración (reloj inyectado) | Backend |

Cada capa solo llama a la de abajo.

## Alternativas

- **Todo en los controladores.** Descartada: mezcla HTTP con reglas y no deja probar la fórmula por separado.
- **Arquitectura hexagonal (puertos y adaptadores).** Descartada: más interfaces y clases de las que necesita un MVP de un semestre.

## Consecuencias

- La división de capas coincide con la división de roles: las subtareas `[BE]` y `[DAT]` de Jira tocan carpetas distintas.
- La regla principal (`CalculadoraRiesgo`) se prueba sola, sin levantar Spring.
- Cambiar la memoria por una base de datos solo toca la capa `repository` (ver ADR-003).
