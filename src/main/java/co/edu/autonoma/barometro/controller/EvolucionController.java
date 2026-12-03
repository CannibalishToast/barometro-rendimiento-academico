package co.edu.autonoma.barometro.controller;

import co.edu.autonoma.barometro.dto.EvolucionPromedioResponse;
import co.edu.autonoma.barometro.service.EvolucionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de la evolución del promedio por corte según el contrato (openapi.yaml, RF-08).
 */
@RestController
public class EvolucionController {

    private final EvolucionService evolucionService;

    public EvolucionController(EvolucionService evolucionService) {
        this.evolucionService = evolucionService;
    }

    @GetMapping("/api/materias/{materiaId}/evolucion")
    public EvolucionPromedioResponse consultar(@PathVariable Long materiaId) {
        return evolucionService.consultar(materiaId);
    }
}
