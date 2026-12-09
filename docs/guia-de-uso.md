# Guía de uso · Barómetro de Rendimiento Académico v1.0.0

Jira: SCRUM-88 ([TT-14]). Para el equipo que continúe el proyecto: cómo arrancar la API, correr las pruebas, usar Postman y dónde está cada cosa. Está escrita para seguirla de cero, sin haber trabajado antes en el proyecto.

## 1. Qué es

Una API REST (sin pantallas) que ayuda a un estudiante de la UAM a ver el riesgo de cada materia como un clima: **Despejado, Nublado o Tormenta**. El estudiante registra sus materias y notas a mano; la API calcula cuánto necesita para aprobar, genera alertas antes del cierre del corte y permite pedir tutorías. **No es la fuente oficial de notas**: toda respuesta lo recuerda (RN-03).

Tecnología: Java 21 · Spring Boot 3.5 · Maven (con wrapper, no hay que instalar Maven). Los datos viven **en memoria**: no hay base de datos y todo se borra al reiniciar.

## 2. Qué necesitas instalado

| Herramienta | Para qué | Cómo comprobarlo |
|---|---|---|
| Java 21 (JDK) | Compilar y correr la API | `java -version` muestra 21 |
| Git | Clonar el repositorio | `git --version` |
| Postman (app de escritorio) | Correr la colección de pruebas | Abrir la app |

## 3. Arrancar la API

```powershell
git clone https://github.com/CannibalishToast/barometro-rendimiento-academico.git
cd barometro-rendimiento-academico
git checkout main
.\mvnw.cmd spring-boot:run
```

En macOS o Linux usa `./mvnw` en lugar de `.\mvnw.cmd`. La primera vez tarda porque descarga las dependencias.

Está lista cuando la consola muestra `Started BarometroApplication`. Queda en **http://localhost:8080**. Para comprobarlo, abre en el navegador http://localhost:8080/api/materias: debe mostrar 16 materias. Para detenerla: `Ctrl + C`.

`main` tiene la versión entregada (v1.0.0); `develop` tiene lo último integrado.

## 4. Correr las pruebas automatizadas

```powershell
.\mvnw.cmd test
```

Debe terminar en **BUILD SUCCESS** con `Tests run: 143, Failures: 0, Errors: 0` (v1.0.0). No hace falta tener la API arrancada: las pruebas levantan lo que necesitan.

## 5. Correr la colección de Postman

La colección tiene los casos de la matriz de pruebas (CP-01 a CP-72) con verificaciones automáticas.

1. Arranca la API (sección 3). **Tiene que estar recién iniciada**: varios casos crean datos y otros esperan el estado inicial.
2. En Postman: **Import** → arrastra `docs/pruebas/barometro-matriz.postman_collection.json`.
3. Pasa el mouse sobre la colección «Barómetro – Matriz de pruebas (SCRUM-9)» → **…** → **Run collection**.
4. Deja todos los requests marcados y **en orden** (RF-01 a RF-08) → **Run**.
5. Resultado esperado en v1.0.0: **71 requests y 279 verificaciones, 0 fallos**.

Reglas importantes:

- **No corras una carpeta suelta** (salvo RF-01, RF-03 y RF-04): RF-02 usa la materia que crea RF-01, RF-06 usa la alerta que crea RF-05, RF-07 las tutorías de RF-06 y RF-08 la materia de RF-05.
- **Para repetir la corrida, reinicia la API** (`Ctrl + C` y otra vez `spring-boot:run`). Si no, fallan los casos que esperan el estado inicial.
- La dirección está en la variable de la colección `baseUrl` (`http://localhost:8080`). Si cambias el puerto, cámbiala ahí.
- Si un caso falla, haz clic en él y mira la pestaña **Body** de la respuesta: el mensaje `error` dice qué validación respondió.

## 6. Endpoints

El contrato completo (campos, ejemplos y mensajes de error) está en `src/main/resources/openapi.yaml`.

| Método y ruta | Qué hace | RF |
|---|---|---|
| `POST /api/materias` | Registra una materia (nombre, docente, horario, salón) | RF-01 |
| `GET /api/materias` | Lista las materias del estudiante | RF-01 |
| `POST /api/materias/{id}/notas` | Registra una nota en un corte (valor 0.0 a 5.0, porcentaje hasta 100 por corte) | RF-02 |
| `GET /api/materias/{id}/notas` | Notas agrupadas por corte | RF-02 |
| `GET /api/materias/{id}/estado` | Información completa o incompleta y nivel de riesgo | RF-03, RF-04 |
| `GET /api/pronostico` | Riesgo de todas las materias y resumen | RF-05 |
| `GET /api/alertas` | Alertas generadas, de la más reciente a la más antigua | RF-05 |
| `POST /api/tutorias` | Solicita una tutoría desde una materia o una alerta | RF-06 |
| `GET /api/tutorias?estado=` | Historial de tutorías, con filtro opcional por estado | RF-07 |
| `GET /api/materias/{id}/evolucion` | Nota y promedio acumulado de cada corte | RF-08 |

Ejemplo para registrar una materia:

```json
POST http://localhost:8080/api/materias
{
  "nombre": "Cálculo Integral",
  "docente": "Docente de ejemplo",
  "horario": { "dias": ["LUNES", "MIERCOLES"], "horaInicio": "08:00", "horaFin": "10:00" },
  "salon": "B-204"
}
```

Las horas van con dos dígitos (`"08:00"`, no `"8:00"`).

## 7. Datos de ejemplo: qué materia usar para cada caso

Al arrancar, la API carga datos del estudiante de prueba (id 1). Son inventados, sin información real. Cada corte de las materias 6 a 16 tiene una sola nota de 100%.

| Id | Materia | Notas | Sirve para probar |
|---|---|---|---|
| 1 | Cálculo Diferencial | Ninguna | Materia sin notas: incompleta, sin riesgo, evolución vacía |
| 2 | Álgebra Lineal | Corte 1 = 100%, corte 2 = 60% | Información incompleta (RF-04); notas agrupadas por corte |
| 3 | Programación Orientada a Objetos | Corte 1 = 80% | Agregar 30% supera el 100% (rechazo) |
| 4 | Estructuras de Datos | Los 3 cortes al 100% | Información completa, Despejado (nota final 3.8) |
| 5 | Bases de Datos | Corte 1 = 70% | Agregar 30% llega justo al 100% (se acepta) |
| 6 | Física Mecánica | 3.0 · 2.5 | Despejado, nota necesaria 3.36; evolución 3.0 → 2.73 |
| 7 | Química General | 2.5 · 2.5 | Nublado, nota necesaria 3.79 |
| 8 | Estadística | 1.9 · 3.3 | Límite 3.5 → Despejado |
| 9 | Probabilidad | 0.5 · 3.5 | Límite 4.5 → Nublado |
| 10 | Física Eléctrica | 0.5 · 3.0 | Nota necesaria 5.0 → Tormenta |
| 11 | Ecuaciones Diferenciales | 1.5 · 2.0 | Nota necesaria 5.14 → Tormenta (aprobar ya no es posible) |
| 12 | Inglés I | 5.0 · 5.0 | Ya aprobó: nota necesaria 0, Despejado |
| 13 | Ética | 3.0 · 3.0 · 3.0 | Sin porcentaje pendiente, nota final 3.0 → Despejado |
| 14 | Contabilidad | 2.6 · 3.1 · 3.1 | Nota final 2.95 se redondea a 3.0 → Despejado (art. 39) |
| 15 | Economía | 2.8 · 3.0 · 3.0 | Nota final 2.94 se redondea a 2.9 → Tormenta |
| 16 | Sistemas Operativos | 2.9 · 2.9 · 2.9 | Nota final 2.9 → Tormenta |

Tutorías precargadas: id 1 de Química General (materia 7) en **CONFIRMADA** y id 2 de Ecuaciones Diferenciales (materia 11) en **REALIZADA**. Ninguna viene de una alerta.

Las materias precargadas no tienen alertas, porque sus notas no entran por la API. Para ver una alerta, crea una materia y registra notas que la dejen en Nublado o Tormenta (por ejemplo, corte 1 = 3.0 y corte 2 = 0.5 da Tormenta).

## 8. Configuración

Todo se cambia en `src/main/resources/application.properties` o al arrancar, sin tocar el código.

| Tema | Cómo funciona hoy | Cómo cambiarlo |
|---|---|---|
| Almacenamiento | En memoria (repositorios con colecciones Java). Se borra al reiniciar | Para persistir hay que cambiar los repositorios de `repository/` (la idea acordada es Spring Data JPA con PostgreSQL) |
| Estudiante | No hay inicio de sesión: todo es del estudiante fijo con id 1 (`DatosDePrueba.ESTUDIANTE_PRUEBA_ID`) | Llega con la autenticación (RN-04, casos diferidos CP-D5 y CP-D6) |
| Datos de prueba | Se cargan al arrancar | Apagarlos: `barometro.datos-prueba.habilitados=false` |
| Cierre de los cortes | 5/09/2026, 17/10/2026 y 28/11/2026 (semestre de prueba). Con esas fechas, las alertas de un corte ya cerrado salen con días negativos (decisión del PO para la v1.0.0: se deja así; ver release notes) | `barometro.calendario.cierre-corte-1`, `-2` y `-3` (formato AAAA-MM-DD) |
| Puerto | 8080 | `server.port` |

Para cambiar una propiedad solo en una ejecución, sin editar el archivo:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--barometro.datos-prueba.habilitados=false"
```

Si apagas los datos de prueba, la colección de Postman falla, porque usa las materias 1 a 16.

## 9. Reglas de cálculo (resumen)

- Los cortes pesan **30%, 35% y 35%** (art. 37 del Reglamento Estudiantil). Dentro de cada corte, las notas suman hasta 100%.
- Solo se calcula riesgo con **información completa**: cada corte con notas suma 100%. Si no, el estado es `INFORMACION_INCOMPLETA` y no hay riesgo ni alerta (RN-01).
- **Nota necesaria** = (2.95 − nota acumulada) / (porcentaje restante / 100). Se usa 2.95 porque la definitiva se redondea a un decimal (art. 39).
- **Despejado** ≤ 3.5 < **Nublado** ≤ 4.5 < **Tormenta**.
- La **alerta** sale al registrar una nota que deja la materia completa en Nublado o Tormenta, para el corte en curso, con 14 días de anticipación al cierre (máximo una por materia y corte). Siempre trae la opción de tutoría (RN-02).

El detalle, con los casos especiales, está en `docs/modelo-datos.md` y en el documento de definición de umbrales de la carpeta compartida.

## 10. Dónde está cada documento

### En el repositorio

| Documento | Dónde |
|---|---|
| Contrato de la API (OpenAPI) | `src/main/resources/openapi.yaml` |
| Modelo de datos, diagrama y regla de riesgo | `docs/modelo-datos.md` y `docs/modelo-datos.png` |
| Matriz de pruebas (casos, CA y regresión del release) | `docs/matriz-pruebas.md` |
| Colección de Postman | `docs/pruebas/barometro-matriz.postman_collection.json` |
| Arquitectura (C4 niveles 1 y 2) | `docs/arquitectura/c4.md` |
| Decisiones de arquitectura (ADR-001 a ADR-009) | `docs/adr/` (índice en `docs/adr/README.md`) |
| Release notes de la v1.0.0 | `docs/release-notes-v1.0.0.md` |
| Acta de aceptación de la v1.0.0 | `docs/acta-aceptacion-v1.0.0.md` |
| Métricas de cierre | `docs/metricas-cierre.md` |
| Esta guía | `docs/guia-de-uso.md` |

### Enlaces

| Recurso | Enlace |
|---|---|
| Repositorio | https://github.com/CannibalishToast/barometro-rendimiento-academico |
| Release v1.0.0 (etiqueta y GitHub Release) | https://github.com/CannibalishToast/barometro-rendimiento-academico/releases/tag/v1.0.0 |
| Jira (requisitos, sprints, CA y evidencias) | https://desarrollo-proyectos-software.atlassian.net/jira/software/projects/SCRUM/boards/1 |

### En la carpeta compartida del equipo

Documento de definición de umbrales (fórmula de riesgo), guía de sustentación final, video de la demo, diapositivas, postmortem y una copia de esta guía.

Organización del código (`src/main/java/co/edu/autonoma/barometro/`):

| Paquete | Contiene |
|---|---|
| `controller/` | Endpoints REST |
| `service/` | Reglas de negocio (`CalculadoraRiesgo`, estado, alertas, tutorías, evolución) |
| `dto/` | Objetos de entrada y salida de la API |
| `model/` | Entidades (Materia, Nota, Alerta, Tutoría) |
| `repository/` | Repositorios en memoria, datos de prueba y calendario de cortes |
| `exception/` | Manejo de errores (400, 403, 404) |
| `config/` | Reloj del sistema |

## 11. Política de ramas y trabajo con Git

- `main`: versión estable entregada. Solo recibe PR desde `develop`.
- `develop`: integración. Todo entra por PR revisado.
- `feature/SCRUM-XX-descripcion`: una rama por subtarea de Jira, creada desde `develop` actualizado. Con el ID en el nombre, Jira la vincula sola.

```powershell
git checkout develop
git pull origin develop
git checkout -b feature/SCRUM-123-descripcion-corta
# ... cambios ...
.\mvnw.cmd test
git add <archivos>
git commit -m "feat(SCRUM-123): descripcion del cambio"
git push -u origin feature/SCRUM-123-descripcion-corta
```

- Commits: `tipo(SCRUM-XX): descripción`, con tipo `feat`, `fix`, `test`, `docs` o `chore`.
- PR hacia `develop` con el ID en el título (`SCRUM-123: ...`), con revisor. Antes de pedir revisión, `mvnw test` debe estar en verde.
- Flujo con Calidad: Backend termina su rama → Calidad corre la colección sobre esa rama → Backend abre el PR → Producto revisa y fusiona → Calidad corre la regresión en `develop`.
- Cada rol toca solo lo suyo: Datos en `model/`, `repository/` y `docs/`; Backend en `controller/`, `service/`, `dto/` y `exception/`. `pom.xml` y el wrapper se cambian solo con acuerdo del equipo.

## 12. Problemas comunes

| Síntoma | Causa | Solución |
|---|---|---|
| `Port 8080 was already in use` | Otra instancia sigue corriendo | Ciérrala con `Ctrl + C` o cambia `server.port` |
| `mvnw` no se reconoce | Estás fuera de la carpeta del proyecto o en PowerShell sin `.\` | `cd` a la carpeta y usa `.\mvnw.cmd` |
| Fallan varios casos de Postman en una segunda corrida | La API no se reinició | Reinicia la API y vuelve a correr la colección completa |
| Falla casi toda la carpeta RF-02 o RF-06 | Se corrió la carpeta suelta | Corre la colección completa en orden |
| 400 "El formato de los datos enviados no es válido." | JSON mal formado o una hora como `"8:00"` | Usa `"08:00"` y revisa comas y comillas |
| Las alertas muestran días negativos | Las fechas de cierre de prueba ya pasaron | Cambia `barometro.calendario.cierre-corte-*` |
