package co.edu.autonoma.barometro.model;

/**
 * Estados de una solicitud de tutoría (RF-06 y RF-07), según el documento de la
 * fórmula de riesgo (sección 2) y el contrato del Sprint 3.
 *
 * <p>Toda solicitud nace en SOLICITADA. Los demás estados los asigna el tutor cuando
 * exista su rol.</p>
 */
public enum EstadoTutoria {
    SOLICITADA,
    CONFIRMADA,
    CANCELADA,
    REALIZADA
}
