package co.edu.autonoma.barometro.controller;

import co.edu.autonoma.barometro.dto.TutoriaRequest;
import co.edu.autonoma.barometro.dto.TutoriaResponse;
import co.edu.autonoma.barometro.exception.RecursoNoEncontradoException;
import co.edu.autonoma.barometro.exception.ReglaDeNegocioException;
import co.edu.autonoma.barometro.exception.SinPermisoException;
import co.edu.autonoma.barometro.model.EstadoTutoria;
import co.edu.autonoma.barometro.service.TutoriaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TutoriaController.class)
class TutoriaControllerTest {

    private static final String VALIDA = """
            {"materiaId": 2, "alertaId": 1, "motivo": "Repasar matrices"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TutoriaService tutoriaService;

    private ResultActions enviar(String json) throws Exception {
        return mockMvc.perform(post("/api/tutorias").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void solicitudValidaResponde201ConElFormatoDelContrato() throws Exception {
        when(tutoriaService.solicitar(new TutoriaRequest(2L, 1L, "Repasar matrices")))
                .thenReturn(new TutoriaResponse(1L, 2L, "Álgebra Lineal", 1L, "Repasar matrices",
                        "SOLICITADA", LocalDateTime.of(2026, 11, 10, 10, 0)));

        enviar(VALIDA)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.materiaId").value(2))
                .andExpect(jsonPath("$.materia").value("Álgebra Lineal"))
                .andExpect(jsonPath("$.alertaId").value(1))
                .andExpect(jsonPath("$.motivo").value("Repasar matrices"))
                .andExpect(jsonPath("$.estado").value("SOLICITADA"))
                .andExpect(jsonPath("$.fechaSolicitud").value("2026-11-10T10:00:00"));
    }

    @Test
    void sinMotivoResponde400() throws Exception {
        enviar("{\"materiaId\": 2, \"motivo\": \"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Falta el motivo de la tutoría."));
        verifyNoInteractions(tutoriaService);
    }

    @Test
    void sinMateriaResponde400() throws Exception {
        enviar("{\"motivo\": \"Repasar\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Falta la materia de la tutoría."));
        verifyNoInteractions(tutoriaService);
    }

    @Test
    void alertaDeOtraMateriaResponde400() throws Exception {
        when(tutoriaService.solicitar(any()))
                .thenThrow(new ReglaDeNegocioException("La alerta no corresponde a esa materia."));

        enviar(VALIDA)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La alerta no corresponde a esa materia."));
    }

    @Test
    void materiaDeOtroEstudianteResponde403() throws Exception {
        when(tutoriaService.solicitar(any())).thenThrow(new SinPermisoException("Sin permiso."));

        enviar(VALIDA).andExpect(status().isForbidden());
    }

    @Test
    void materiaQueNoExisteResponde404() throws Exception {
        when(tutoriaService.solicitar(any()))
                .thenThrow(new RecursoNoEncontradoException("La materia no existe."));

        enviar(VALIDA)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("La materia no existe."));
    }

    @Test
    void historialResponde200ConElFormatoDelContrato() throws Exception {
        when(tutoriaService.listar(null)).thenReturn(List.of(new TutoriaResponse(1L, 2L, "Álgebra Lineal",
                null, "Repasar matrices", "CONFIRMADA", LocalDateTime.of(2026, 11, 10, 10, 0))));

        mockMvc.perform(get("/api/tutorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].materia").value("Álgebra Lineal"))
                .andExpect(jsonPath("$[0].alertaId").isEmpty())
                .andExpect(jsonPath("$[0].estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$[0].fechaSolicitud").value("2026-11-10T10:00:00"));
    }

    @Test
    void historialConFiltroSoloPideEseEstado() throws Exception {
        when(tutoriaService.listar(EstadoTutoria.REALIZADA)).thenReturn(List.of(new TutoriaResponse(3L, 2L,
                "Álgebra Lineal", null, "Repasar", "REALIZADA", LocalDateTime.of(2026, 10, 1, 10, 0))));

        mockMvc.perform(get("/api/tutorias").param("estado", "REALIZADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].estado").value("REALIZADA"));
    }

    @Test
    void sinSolicitudesRespondeListaVaciaYNoUnError() throws Exception {
        when(tutoriaService.listar(null)).thenReturn(List.of());

        mockMvc.perform(get("/api/tutorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void estadoQueNoExisteResponde400() throws Exception {
        mockMvc.perform(get("/api/tutorias").param("estado", "OTRO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El valor de 'estado' no es válido."));
        verifyNoInteractions(tutoriaService);
    }
}
