package co.edu.autonoma.barometro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Datos para solicitar una tutoría (esquema TutoriaEntrada del contrato, RF-06).
 *
 * <p>alertaId es opcional: solo viene si la tutoría se pide desde una alerta (RN-02).
 * Que la materia exista y que la alerta sea de esa materia se revisa en el servicio.
 */
public record TutoriaRequest(

        @NotNull(message = "Falta la materia de la tutoría.")
        Long materiaId,

        Long alertaId,

        @NotBlank(message = "Falta el motivo de la tutoría.")
        String motivo
) {
}
