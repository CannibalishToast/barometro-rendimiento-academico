package co.edu.autonoma.barometro.service;

import co.edu.autonoma.barometro.dto.TutoriaRequest;
import co.edu.autonoma.barometro.dto.TutoriaResponse;
import co.edu.autonoma.barometro.exception.RecursoNoEncontradoException;
import co.edu.autonoma.barometro.exception.ReglaDeNegocioException;
import co.edu.autonoma.barometro.exception.SinPermisoException;
import co.edu.autonoma.barometro.model.Alerta;
import co.edu.autonoma.barometro.model.EstadoTutoria;
import co.edu.autonoma.barometro.model.Materia;
import co.edu.autonoma.barometro.model.NivelRiesgo;
import co.edu.autonoma.barometro.model.Tutoria;
import co.edu.autonoma.barometro.repository.AlertaRepository;
import co.edu.autonoma.barometro.repository.MateriaRepository;
import co.edu.autonoma.barometro.repository.TutoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TutoriaServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Bogota");
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 10, 10, 0);

    private MateriaRepository materiaRepository;
    private TutoriaRepository tutoriaRepository;
    private TutoriaService service;
    private Long materiaId;
    private Long otraMateriaId;
    private Long materiaAjenaId;
    private Long alertaId;

    @BeforeEach
    void preparar() {
        materiaRepository = new MateriaRepository();
        AlertaRepository alertaRepository = new AlertaRepository();
        tutoriaRepository = new TutoriaRepository();
        service = new TutoriaService(materiaRepository, alertaRepository, tutoriaRepository,
                Clock.fixed(AHORA.atZone(ZONA).toInstant(), ZONA));

        materiaId = materia(1L, "Álgebra Lineal");
        otraMateriaId = materia(1L, "Cálculo");
        materiaAjenaId = materia(2L, "Física");
        alertaId = alertaRepository.guardar(new Alerta(null, materiaId, 3, NivelRiesgo.NUBLADO, 3.79,
                AHORA, LocalDate.of(2026, 11, 28), 18)).getId();
    }

    private Long materia(Long idEstudiante, String nombre) {
        return materiaRepository.guardar(new Materia(null, idEstudiante, nombre, "Profe",
                List.of("Lunes"), LocalTime.of(8, 0), LocalTime.of(10, 0), "Salón 1")).getId();
    }

    private void verificarQueNoSeGuardoNada() {
        assertTrue(tutoriaRepository.listarPorEstudiante(1L).isEmpty());
    }

    @Test
    void desdeUnaAlertaGuardaSuIdYNaceSolicitada() {
        TutoriaResponse tutoria = service.solicitar(new TutoriaRequest(materiaId, alertaId, "Repasar matrices"));

        assertEquals(new TutoriaResponse(1L, materiaId, "Álgebra Lineal", alertaId,
                "Repasar matrices", "SOLICITADA", AHORA), tutoria);
        assertEquals(1, tutoriaRepository.listarPorEstudiante(1L).size());
    }

    @Test
    void desdeLaMateriaNoNecesitaAlerta() {
        TutoriaResponse tutoria = service.solicitar(new TutoriaRequest(materiaId, null, "Repasar matrices"));

        assertNull(tutoria.alertaId());
        assertEquals("SOLICITADA", tutoria.estado());
    }

    @Test
    void alertaDeOtraMateriaSeRechazaYNoSeGuarda() {
        ReglaDeNegocioException error = assertThrows(ReglaDeNegocioException.class,
                () -> service.solicitar(new TutoriaRequest(otraMateriaId, alertaId, "Repasar")));

        assertEquals("La alerta no corresponde a esa materia.", error.getMessage());
        verificarQueNoSeGuardoNada();
    }

    @Test
    void alertaQueNoExisteSeRechazaYNoSeGuarda() {
        assertThrows(ReglaDeNegocioException.class,
                () -> service.solicitar(new TutoriaRequest(materiaId, 99L, "Repasar")));
        verificarQueNoSeGuardoNada();
    }

    @Test
    void materiaQueNoExisteLanzaNoEncontradoYNoSeGuarda() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.solicitar(new TutoriaRequest(99L, null, "Repasar")));
        verificarQueNoSeGuardoNada();
    }

    @Test
    void materiaDeOtroEstudianteLanzaSinPermisoYNoSeGuarda() {
        SinPermisoException error = assertThrows(SinPermisoException.class,
                () -> service.solicitar(new TutoriaRequest(materiaAjenaId, null, "Repasar")));

        assertEquals("Solo el estudiante dueño de la materia puede solicitar tutorías.", error.getMessage());
        verificarQueNoSeGuardoNada();
    }

    // Guarda una tutoría ya existente, sin pasar por el POST
    private void tutoria(Long idEstudiante, Long idMateria, String motivo, EstadoTutoria estado, int dia) {
        tutoriaRepository.guardar(new Tutoria(null, idEstudiante, idMateria, null, motivo, estado,
                LocalDateTime.of(2026, 10, dia, 10, 0)));
    }

    @Test
    void historialTraeTodasDeLaMasRecienteALaMasAntigua() {
        tutoria(1L, materiaId, "Vieja", EstadoTutoria.REALIZADA, 1);
        tutoria(1L, otraMateriaId, "Nueva", EstadoTutoria.CONFIRMADA, 20);

        List<TutoriaResponse> historial = service.listar(null);

        assertEquals(List.of("Nueva", "Vieja"), historial.stream().map(TutoriaResponse::motivo).toList());
        assertEquals("Cálculo", historial.get(0).materia());
        assertEquals("CONFIRMADA", historial.get(0).estado());
    }

    @Test
    void historialSeFiltraPorEstado() {
        tutoria(1L, materiaId, "Vieja", EstadoTutoria.REALIZADA, 1);
        tutoria(1L, otraMateriaId, "Nueva", EstadoTutoria.CONFIRMADA, 20);

        List<TutoriaResponse> historial = service.listar(EstadoTutoria.REALIZADA);

        assertEquals(List.of("Vieja"), historial.stream().map(TutoriaResponse::motivo).toList());
    }

    @Test
    void laTutoriaSolicitadaApareceEnElHistorial() {
        TutoriaResponse solicitada = service.solicitar(new TutoriaRequest(materiaId, alertaId, "Repasar matrices"));

        assertEquals(List.of(solicitada), service.listar(null));
    }

    @Test
    void historialNoTraeTutoriasDeOtroEstudiante() {
        tutoria(2L, materiaAjenaId, "Ajena", EstadoTutoria.SOLICITADA, 5);

        assertTrue(service.listar(null).isEmpty());
    }
}
