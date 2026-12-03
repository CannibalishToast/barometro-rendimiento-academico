package co.edu.autonoma.barometro.controller;

import co.edu.autonoma.barometro.dto.EvolucionCorte;
import co.edu.autonoma.barometro.dto.EvolucionPromedioResponse;
import co.edu.autonoma.barometro.exception.RecursoNoEncontradoException;
import co.edu.autonoma.barometro.exception.SinPermisoException;
import co.edu.autonoma.barometro.service.EstadoMateriaService;
import co.edu.autonoma.barometro.service.EvolucionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EvolucionController.class)
class EvolucionControllerTest {

    private static final String URL = "/api/materias/2/evolucion";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EvolucionService evolucionService;

    @Test
    void evolucionResponde200ConElFormatoDelContrato() throws Exception {
        when(evolucionService.consultar(2L)).thenReturn(new EvolucionPromedioResponse(2L, "Álgebra Lineal",
                List.of(new EvolucionCorte(1, 30.0, 4.0, 4.0), new EvolucionCorte(2, 35.0, 3.0, 3.46)),
                EstadoMateriaService.AVISO));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.materiaId").value(2))
                .andExpect(jsonPath("$.materia").value("Álgebra Lineal"))
                .andExpect(jsonPath("$.cortes[0].corte").value(1))
                .andExpect(jsonPath("$.cortes[0].peso").value(30.0))
                .andExpect(jsonPath("$.cortes[1].nota").value(3.0))
                .andExpect(jsonPath("$.cortes[1].promedioHastaAqui").value(3.46))
                .andExpect(jsonPath("$.aviso").value(EstadoMateriaService.AVISO));
    }

    @Test
    void materiaQueNoExisteResponde404() throws Exception {
        when(evolucionService.consultar(2L)).thenThrow(new RecursoNoEncontradoException("La materia no existe."));

        mockMvc.perform(get(URL))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("La materia no existe."));
    }

    @Test
    void materiaDeOtroEstudianteResponde403() throws Exception {
        when(evolucionService.consultar(2L)).thenThrow(new SinPermisoException("Sin permiso."));

        mockMvc.perform(get(URL)).andExpect(status().isForbidden());
    }
}
