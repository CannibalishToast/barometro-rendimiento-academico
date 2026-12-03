package co.edu.autonoma.barometro.dto;

import java.util.List;

/**
 * Evolución del promedio de una materia por corte (esquema EvolucionPromedio del contrato, RF-08).
 */
public record EvolucionPromedioResponse(Long materiaId, String materia,
                                        List<EvolucionCorte> cortes, String aviso) {
}
