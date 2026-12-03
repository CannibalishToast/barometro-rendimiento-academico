package co.edu.autonoma.barometro.controller;

import co.edu.autonoma.barometro.dto.TutoriaRequest;
import co.edu.autonoma.barometro.dto.TutoriaResponse;
import co.edu.autonoma.barometro.model.EstadoTutoria;
import co.edu.autonoma.barometro.service.TutoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de tutorías según el contrato (openapi.yaml): solicitar una tutoría (RF-06)
 * y consultar el historial, con filtro opcional por estado (RF-07).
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

    @GetMapping
    public List<TutoriaResponse> listar(@RequestParam(required = false) EstadoTutoria estado) {
        return tutoriaService.listar(estado);
    }
}
