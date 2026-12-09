# ADR-001 · API REST sin pantallas

**Estado:** Aceptada · Sprint 1

## Contexto

El problema es que el estudiante no conoce con exactitud sus notas y se entera tarde de que va perdiendo una materia. El valor del producto está en las reglas: calcular el riesgo, detectar información incompleta y alertar a tiempo. El equipo tiene tres personas (Producto e Integración, Backend, Datos y Calidad) y ningún rol de frontend, y el semestre da para tres sprints de desarrollo.

## Decisión

El MVP es una **API REST** (JSON sobre HTTP), sin interfaz gráfica. Se usa y se prueba con Postman; la colección está en `docs/pruebas/`.

## Alternativas

- **Aplicación web o móvil completa.** Descartada: no hay rol de frontend y el tiempo se habría ido en pantallas en vez de en las reglas de riesgo.
- **Aplicación de consola.** Descartada: no deja que otro cliente (web, móvil, intraUAM) la use después.

## Consecuencias

- Todo el esfuerzo fue a las reglas de negocio y a su verificación (72 casos ejecutables en la matriz y 143 pruebas automatizadas).
- Cualquier pantalla futura puede construirse sobre el mismo contrato sin tocar el backend.
- Para el estudiante, hoy el producto no es usable sin una herramienta como Postman. Las pantallas quedan en el backlog pendiente.
