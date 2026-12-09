# ADR-005 · Validaciones críticas en el backend

**Estado:** Aceptada · Sprint 2 · Requisitos: RNF-04, RNF-03, RN-01, RN-04

## Contexto

Las notas las ingresa el estudiante a mano. Una nota fuera de 0.0 a 5.0, un corte que pasa del 100% o una materia ajena darían un riesgo falso o una alerta incorrecta. Además, cualquier cliente futuro (pantalla web, móvil) podría saltarse sus propias validaciones.

## Decisión

Todas las validaciones críticas se hacen en el **backend**, en dos niveles:

- **`dto`**: formato y obligatorios (Bean Validation). Ejemplo: falta el salón, la nota no está entre 0.0 y 5.0.
- **`service`**: reglas de negocio. Ejemplo: los porcentajes del corte no pueden pasar de 100%, la materia debe ser del estudiante (403), no se calcula riesgo ni se alerta con información incompleta (RN-01, RNF-03).

Si algo no es válido, **no se guarda nada** y se responde con el mensaje del contrato.

## Alternativas

- **Validar solo en el cliente.** Descartada: el MVP no tiene cliente propio y cualquier llamada directa a la API se lo saltaría.

## Consecuencias

- Las pruebas se hacen directamente contra la API (CA-04.6): si la API rechaza el dato, está protegido para cualquier cliente.
- Los casos de "no modificación" de la matriz verifican que un rechazo no deja datos a medias.
- Las reglas viven en un solo lugar, el servicio.
