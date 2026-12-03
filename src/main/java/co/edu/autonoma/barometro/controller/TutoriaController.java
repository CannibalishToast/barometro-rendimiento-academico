package co.edu.autonoma.barometro.controller;

import co.edu.autonoma.barometro.dto.TutoriaRequest;
import co.edu.autonoma.barometro.dto.TutoriaResponse;
import co.edu.autonoma.barometro.service.TutoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de tutorías según el contrato (openapi.yaml): solicitar una tutoría (RF-06).
 */
@RestController
@RequestMapping("/api/tutorias")
public class TutoriaController {

    private final TutoriaService tutoriaService;

    public TutoriaController(TutoriaService tutoriaService) {
        this.tutoriaService = tutoriaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutoriaResponse solicitar(@Valid @RequestBody TutoriaRequest request) {
        return tutoriaService.solicitar(request);
    }
}
