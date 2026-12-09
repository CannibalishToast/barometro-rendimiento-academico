# ADR-009 · Fórmula de riesgo según el reglamento de la UAM

**Estado:** Aceptada · Sprint 3 (TT-13) · Requisitos: RF-03, RF-05, RN-01

## Contexto

En el Sprint 2, RF-03 y RF-05 no se pudieron hacer porque la fórmula de riesgo no estaba definida, y el PO movió ambos al Sprint 3. Una fórmula inventada por el equipo podía dar alertas que no coincidieran con cómo se pierde de verdad una materia en la UAM.

## Decisión

La fórmula sale del documento del equipo *"Definición y validación de la fórmula de riesgo"* (TT-13) y del **Reglamento General Estudiantil de la UAM** (Acuerdo 001 de 2026):

- **Art. 37:** los cortes pesan 30%, 35% y 35%.
- **Art. 39:** la nota de cada corte y la definitiva se redondean a un decimal; se aprueba con 3.0.
- Solo cuentan los **cortes completos**; dentro de cada corte los porcentajes suman 100%.
- **Nota necesaria** = (2.95 − nota acumulada) / (porcentaje restante / 100). Se apunta a 2.95 porque ya redondea a 3.0.
- Clasificación: hasta 3.5 ☀️ Despejado, hasta 4.5 ⛅ Nublado, más de 4.5 ⛈️ Tormenta (límites incluidos).
- Con los tres cortes completos: nota final redondeada de 3.0 o más es Despejado; menos, Tormenta.
- Si falta información, no se calcula riesgo ni se alerta: se muestra "Información incompleta" (RN-01).

Toda la fórmula vive en una sola clase: `service/CalculadoraRiesgo`.

## Alternativas

- **Promedio simple de las notas registradas.** Descartada: ignora el peso de cada corte y lo que falta por evaluar.
- **Umbrales inventados por el equipo.** Descartada: no se podrían justificar ante el estudiante ni la profesora.

## Consecuencias

- Cada resultado se puede verificar a mano con el reglamento; la matriz calcula los esperados así (CA-08.5).
- Los datos de ejemplo 6 a 16 cubren un caso de la fórmula cada uno, incluidos los límites.
- Si la UAM cambia el reglamento, el cambio se hace en una sola clase.
- La lección para el proceso: definir la regla de negocio principal antes de planear las historias que dependen de ella.
