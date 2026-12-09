# ADR-007 · Reloj inyectado

**Estado:** Aceptada · Sprint 3 · Requisitos: RF-05, RNF-01, RF-06

## Contexto

Cada alerta guarda su fecha de generación y los **días para el cierre del corte** (RNF-01), y cada tutoría su fecha de solicitud. Si el código usa la fecha real, una prueba que pasa hoy falla mañana, porque los días para el cierre cambian.

## Decisión

El reloj del sistema es un bean (`java.time.Clock`) definido en `config/RelojConfig`. Los servicios usan `LocalDate.now(reloj)` en vez de `LocalDate.now()`. En las pruebas se reemplaza por un **reloj fijo**. Las fechas de cierre de los cortes también son configurables (`barometro.calendario.cierre-corte-1`, `-2` y `-3`; por defecto 05/09, 17/10 y 28/11 de 2026).

## Alternativas

- **Usar la fecha real y ajustar las pruebas.** Descartada: pruebas frágiles que dependen del día en que se corren.

## Consecuencias

- Las 143 pruebas dan el mismo resultado cualquier día.
- Con la fecha real, después del cierre de un corte los días para el cierre salen **negativos** (el corte 3 cerró el 28/11/2026). Se decidió dejarlo así y declararlo como problema conocido en la release v1.0.0.
- Para demostrar alertas con días positivos basta con cambiar las fechas de cierre en la configuración.
