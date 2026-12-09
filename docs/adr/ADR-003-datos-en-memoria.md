# ADR-003 · Datos en memoria, sin base de datos

**Estado:** Aceptada · Sprint 1

## Contexto

El objetivo del MVP es validar la fórmula de riesgo y las alertas, no operar con estudiantes reales. Una base de datos agrega instalación, configuración y migraciones para todo el equipo y para quien revise el proyecto.

## Decisión

Los repositorios guardan los datos en **colecciones Java en memoria**. Al arrancar se cargan datos de ejemplo (`DatosDePrueba`): 16 materias del estudiante 1, cada una con un caso de la fórmula, y 2 tutorías. Se desactivan con `barometro.datos-prueba.habilitados=false`.

## Alternativas

- **Base de datos relacional (PostgreSQL o MySQL).** Descartada para el MVP: obliga a instalarla o a usar Docker para correr el proyecto.
- **Base de datos embebida (H2).** Descartada: agrega JPA y entidades anotadas sin aportar a lo que se quería validar.

## Consecuencias

- El proyecto corre con un solo comando (`.\mvnw.cmd spring-boot:run`) y sin instalar nada más que Java 21.
- Las pruebas son rápidas y repetibles: cada arranque empieza con los mismos datos.
- **Todo se borra al reiniciar.** No sirve para uso real; la persistencia queda en el backlog pendiente.
- Los repositorios no validan (eso es del servicio), así que cambiarlos por una base de datos no cambia las reglas.
