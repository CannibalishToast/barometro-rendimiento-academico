package co.edu.autonoma.barometro.dto;

import java.time.LocalDateTime;

/**
 * Una solicitud de tutoría (esquema Tutoria del contrato, RF-06 y RF-07).
 */
public record TutoriaResponse(Long id, Long materiaId, String materia, Long alertaId,
                              String motivo, String estado, LocalDateTime fechaSolicitud) {
}
