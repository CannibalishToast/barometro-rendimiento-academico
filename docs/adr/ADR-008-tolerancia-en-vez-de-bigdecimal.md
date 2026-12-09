# ADR-008 · Tolerancia de 0.000001 en vez de BigDecimal

**Estado:** Aceptada · Sprint 3 · Requisito: RF-03

## Contexto

La fórmula compara decimales contra límites exactos: la nota necesaria contra 3.5 y 4.5 (límites incluidos) y la nota final contra 3.0. Calidad encontró que con `double` algunos casos daban **3.5000000000000004** o **2.9999999999999996**, y una materia que debía salir Despejado salía Nublado, o una que aprobaba salía perdiendo.

## Decisión

Se mantiene `double` y todas las comparaciones y redondeos usan una **tolerancia de 0.000001** (`CalculadoraRiesgo.TOLERANCIA`):

- `notaNecesaria <= 3.5 + TOLERANCIA` → Despejado.
- `notaNecesaria <= 4.5 + TOLERANCIA` → Nublado.
- `notaFinal >= 3.0 - TOLERANCIA` → aprueba.
- El redondeo a un decimal suma la tolerancia antes de redondear, para que 2.95 dé 3.0.

## Alternativas

- **`BigDecimal` en todo el cálculo.** Descartada: cambia todas las firmas, los DTO y las pruebas, y es más difícil de leer, para notas que tienen como mucho dos decimales.

## Consecuencias

- Los casos límite quedan cubiertos por pruebas y datos de ejemplo: la materia 14 da final 2.95 y aprueba; la 15 da 2.94 y pierde.
- La tolerancia es mucho menor que cualquier diferencia real entre notas (0.01), así que no cambia ningún resultado legítimo.
- Si algún día se manejan montos o más decimales, conviene revisar esta decisión.
