package co.edu.autonoma.barometro;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de punta a punta de RN-02: toda alerta trae la opción de pedir tutoría y, usando la
 * dirección que trae, la solicitud queda SOLICITADA (nunca confirmada).
 */
@SpringBootTest(properties = "barometro.datos-prueba.habilitados=false")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TutoriaDesdeAlertaTest {

    @Autowired
    private MockMvc mockMvc;

    private String enviar(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    // Crea una materia con la misma nota en los cortes 1 y 2
    private void materiaConNotas(String nombre, double valor) throws Exception {
        String materia = enviar("/api/materias", """
                {"nombre": "%s", "docente": "Laura Gómez",
                 "horario": {"dias": ["LUNES"], "horaInicio": "08:00", "horaFin": "10:00"},
                 "salon": "B-204"}
                """.formatted(nombre));
        Number id = JsonPath.read(materia, "$.id");
        for (int corte = 1; corte <= 2; corte++) {
            enviar("/api/materias/" + id + "/notas", """
                    {"corte": %d, "descripcion": "Parcial", "valor": %s, "porcentaje": 100}
                    """.formatted(corte, valor));
        }
    }

    @Test
    void desdeLaAlertaSePuedePedirLaTutoria() throws Exception {
        materiaConNotas("Algebra Lineal", 2.5);
        String alertas = mockMvc.perform(get("/api/alertas"))
                .andReturn().getResponse().getContentAsString();
        Number alertaId = JsonPath.read(alertas, "$[0].id");
        Number materiaId = JsonPath.read(alertas, "$[0].materiaId");
        String direccion = JsonPath.read(alertas, "$[0].tutoria.solicitarEn");

        mockMvc.perform(post(direccion).contentType(MediaType.APPLICATION_JSON).content("""
                        {"materiaId": %s, "alertaId": %s, "motivo": "Repasar matrices"}
                        """.formatted(materiaId, alertaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.alertaId").value(alertaId.intValue()))
                .andExpect(jsonPath("$.materiaId").value(materiaId.intValue()))
                .andExpect(jsonPath("$.estado").value("SOLICITADA"));
    }

    @Test
    void todasLasAlertasTraenLaOpcionDeTutoria() throws Exception {
        materiaConNotas("Algebra Lineal", 2.5);
        materiaConNotas("Fisica", 1.0);

        // Álgebra: una de Nublado. Física: una de Nublado (corte 2) y una de Tormenta (corte 3)
        mockMvc.perform(get("/api/alertas"))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.nivelRiesgo == 'TORMENTA')]", hasSize(1)))
                .andExpect(jsonPath("$[*].tutoria.disponible", hasSize(3)))
                .andExpect(jsonPath("$[*].tutoria.disponible", everyItem(is(true))))
                .andExpect(jsonPath("$[*].tutoria.solicitarEn", everyItem(is("/api/tutorias"))));
    }
}
