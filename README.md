# Barómetro de Rendimiento Académico

API REST que le muestra al estudiante de la UAM el **riesgo de perder cada materia como un clima**, ☀️ Despejado, ⛅ Nublado o ⛈️ Tormenta, y lo alerta **antes del cierre del corte**, a tiempo para corregir o pedir tutoría.

> ⚠️ Este sistema **no es la fuente oficial de notas**. Verifica siempre en intraUAM.

**Versión:** 1.0.0 · [Release notes](docs/release-notes-v1.0.0.md) · Proyecto de Desarrollo de Software, Universidad Autónoma de Manizales · EQUIPO-5

## El problema

El estudiante no conoce con exactitud sus notas porque están repartidas entre intraUAM, UAM Virtual y lo que dice cada profesor. Por eso se da cuenta tarde de que va perdiendo una materia, cuando ya no alcanza a corregir ni a pedir tutoría.

## Qué hace (MVP)

| Requisito | Qué hace | Endpoint |
|---|---|---|
| RF-01 | Registrar materias con docente, horario y salón | `POST /api/materias` · `GET /api/materias` |
| RF-02 | Registrar notas por corte en cada materia | `POST /api/materias/{id}/notas` · `GET /api/materias/{id}/notas` |
| RF-03 · RF-04 | Estado de riesgo de la materia, o "Información incompleta" si faltan notas | `GET /api/materias/{id}/estado` |
| RF-05 · RN-02 | Alertas de riesgo (cada una ofrece pedir tutoría) y pronóstico general | `GET /api/alertas` · `GET /api/pronostico` |
| RF-06 · RF-07 | Solicitar tutoría (desde una alerta o una materia) e historial por estado | `POST /api/tutorias` · `GET /api/tutorias?estado=` |
| RF-08 | Evolución del promedio por corte | `GET /api/materias/{id}/evolucion` |

Reglas: no se alerta con información incompleta (RN-01), toda alerta incluye la opción de tutoría (RN-02), toda respuesta de riesgo trae el aviso de fuente no oficial (RN-03) y cada estudiante solo ve lo suyo (RN-04).

**Errores:** `400` con `{"error": "mensaje"}` para un dato inválido, `403` si la materia no es del estudiante y `404` si no existe.

## Cómo ejecutar

**Requisito:** Java 21. No hace falta instalar Maven ni base de datos.

```powershell
git clone https://github.com/CannibalishToast/barometro-rendimiento-academico.git
cd barometro-rendimiento-academico
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`. En Linux o macOS se usa `./mvnw` en vez de `.\mvnw.cmd`.

**Pruebas automatizadas** (143, deben terminar en `BUILD SUCCESS`):

```powershell
.\mvnw.cmd test
```

**Pruebas manuales:** importa en Postman la colección [`docs/pruebas/barometro-matriz.postman_collection.json`](docs/pruebas/barometro-matriz.postman_collection.json) y córrela en orden con la app recién iniciada. Cada petición corresponde a un caso de la [matriz de pruebas](docs/matriz-pruebas.md).

## Configuración

Todo va en `src/main/resources/application.properties` o como argumento al arrancar.

| Propiedad | Por defecto | Para qué |
|---|---|---|
| `server.port` | `8080` | Puerto de la API |
| `barometro.datos-prueba.habilitados` | `true` | Carga 16 materias y 2 tutorías de ejemplo al arrancar |
| `barometro.calendario.cierre-corte-1` | `2026-09-05` | Fecha de cierre del corte 1 |
| `barometro.calendario.cierre-corte-2` | `2026-10-17` | Fecha de cierre del corte 2 |
| `barometro.calendario.cierre-corte-3` | `2026-11-28` | Fecha de cierre del corte 3 |

Ejemplo, arrancar sin datos de ejemplo:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--barometro.datos-prueba.habilitados=false"
```

**Ten en cuenta:**

- Los datos viven **en memoria**: todo se borra al reiniciar ([ADR-003](docs/adr/ADR-003-datos-en-memoria.md)).
- No hay inicio de sesión: la API trabaja con el **estudiante fijo con id 1** ([ADR-006](docs/adr/ADR-006-estudiante-fijo.md)).

## Cómo se calcula el riesgo

Según el Reglamento General Estudiantil de la UAM (Acuerdo 001 de 2026): los cortes pesan 30%, 35% y 35%, la nota de cada corte se redondea a un decimal y se aprueba con 3.0. Solo cuentan los cortes completos.

**Nota necesaria** = (2.95 − nota acumulada) / (porcentaje restante / 100)

| Nota necesaria | Clima |
|---|---|
| hasta 3.5 | ☀️ Despejado |
| hasta 4.5 | ⛅ Nublado |
| más de 4.5 | ⛈️ Tormenta |

Con los tres cortes completos: nota final de 3.0 o más es Despejado; menos, Tormenta. El detalle está en [ADR-009](docs/adr/ADR-009-formula-reglamento-uam.md) y la implementación en `service/CalculadoraRiesgo`.

## Documentación (paquete de entrega)

| Documento | Dónde |
|---|---|
| Guía de uso para el siguiente equipo | [`docs/guia-de-uso.md`](docs/guia-de-uso.md) |
| Arquitectura (C4 niveles 1 y 2) | [`docs/arquitectura/c4.md`](docs/arquitectura/c4.md) |
| Decisiones de arquitectura (ADR) | [`docs/adr/`](docs/adr/README.md) |
| Contrato de la API (OpenAPI 1.0.0) | [`src/main/resources/openapi.yaml`](src/main/resources/openapi.yaml) |
| Modelo de datos | [`docs/modelo-datos.md`](docs/modelo-datos.md) |
| Matriz de pruebas | [`docs/matriz-pruebas.md`](docs/matriz-pruebas.md) |
| Colección de Postman | [`docs/pruebas/`](docs/pruebas/) |
| Métricas de cierre | [`docs/metricas-cierre.md`](docs/metricas-cierre.md) |
| Release notes v1.0.0 | [`docs/release-notes-v1.0.0.md`](docs/release-notes-v1.0.0.md) |

### Estructura del código

```
src/main/java/co/edu/autonoma/barometro/
├── controller   endpoints, sin reglas de negocio
├── service      reglas de negocio y fórmula de riesgo
├── repository   datos en memoria, calendario y datos de ejemplo
├── model        Materia, Nota, Alerta, Tutoria, NivelRiesgo, EstadoTutoria
├── dto          entradas y salidas con validaciones
├── exception    manejador central de errores
└── config       reloj inyectado
```

## Backlog pendiente (priorizado)

Lo que quedó fuera de la v1.0.0, de mayor a menor prioridad:

| # | Ítem | Por qué importa |
|---|---|---|
| 1 | Inicio de sesión real y roles de profesor y tutor | Hoy todo es del estudiante fijo 1; RN-04 solo se prueba a medias (casos diferidos de la matriz, como CP-D5) |
| 2 | Base de datos | Los datos se pierden al reiniciar |
| 3 | Cambiar el estado de una tutoría (confirmar, cancelar, marcar realizada) | Hoy solo se crean en SOLICITADA; los demás estados solo aparecen en los datos de ejemplo |
| 4 | No alertar, o avisar distinto, cuando el corte ya cerró | Hoy `diasParaCierre` sale negativo (problema conocido) |
| 5 | Pantallas (web o móvil) | El estudiante necesita Postman para usar el MVP |
| 6 | Notificaciones externas (correo, push) | Las alertas solo se ven al consultar la API |
| 7 | Integración con intraUAM y UAM Virtual | El estudiante copia sus notas a mano |
| 8 | Etiquetar en la matriz los casos de CA-04.6, CA-04.7 y CA-08.5 | Tienen evidencia, pero no un caso propio |

## Forma de trabajo

- **Ramas:** `main` es lo entregado, `develop` la integración y `feature/SCRUM-ID-descripcion` una por subtarea.
- **PR siempre a `develop`**, con merge commit; después `develop` pasa a `main` por PR.
- **Commits y PR** llevan el ID de Jira: `feat(SCRUM-75): ...`.
- **Jira:** [desarrollo-proyectos-software.atlassian.net](https://desarrollo-proyectos-software.atlassian.net), proyecto SCRUM. Historias con código RF/RN/RNF y subtareas con prefijo `[BE]`, `[DAT]`, `[QA]` o `[INT]`.

## Equipo

| Rol | Integrante |
|---|---|
| Producto e Integración (PO) | Daniel Cuartas |
| Backend | Andrés Castrillón |
| Datos y Calidad | Sebastián Salazar |
