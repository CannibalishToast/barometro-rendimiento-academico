package co.edu.autonoma.barometro.repository;

import co.edu.autonoma.barometro.model.EstadoTutoria;
import co.edu.autonoma.barometro.model.Tutoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas del repositorio en memoria de tutorías (SCRUM-77, RF-06 y RF-07). */
class TutoriaRepositoryTest {

    private TutoriaRepository repositorio;

    @BeforeEach
    void preparar() {
        repositorio = new TutoriaRepository();
    }

    private static Tutoria tutoria(Long idEstudiante, Long idMateria, Long idAlerta,
                                   EstadoTutoria estado, LocalDateTime fecha) {
        return new Tutoria(null, idEstudiante, idMateria, idAlerta, "Repasar el corte 2", estado, fecha);
    }

    @Test
    void guardarAsignaIdEstadoSolicitadaYFechaDeSolicitud() {
        Tutoria primera = repositorio.guardar(tutoria(1L, 2L, null, null, null));
        Tutoria segunda = repositorio.guardar(tutoria(1L, 3L, null, null, null));

        assertEquals(1L, primera.getId());
        assertEquals(2L, segunda.getId());
        assertEquals(EstadoTutoria.SOLICITADA, primera.getEstado());
        assertNotNull(primera.getFechaSolicitud());
    }

    @Test
    void guardarConservaIdEstadoYFechaSiYaLosTiene() {
        LocalDateTime fecha = LocalDateTime.of(2026, 10, 20, 10, 0);
        Tutoria tutoria = tutoria(1L, 7L, null, EstadoTutoria.CONFIRMADA, fecha);
        tutoria.setId(10L);

        repositorio.guardar(tutoria);

        assertEquals(10L, tutoria.getId());
        assertEquals(EstadoTutoria.CONFIRMADA, tutoria.getEstado());
        assertEquals(fecha, tutoria.getFechaSolicitud());
        assertSame(tutoria, repositorio.buscarPorId(10L).orElseThrow());
    }

    @Test
    void guardarNullLanzaError() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(null));
    }

    @Test
    void guardaLaAlertaQueOriginoLaSolicitud() {
        Tutoria desdeAlerta = repositorio.guardar(tutoria(1L, 2L, 5L, null, null));
        Tutoria directa = repositorio.guardar(tutoria(1L, 2L, null, null, null));

        assertEquals(5L, repositorio.buscarPorId(desdeAlerta.getId()).orElseThrow().getIdAlerta());
        assertNull(repositorio.buscarPorId(directa.getId()).orElseThrow().getIdAlerta());
    }

    @Test
    void buscarTutoriaInexistenteDevuelveVacio() {
        assertTrue(repositorio.buscarPorId(99L).isEmpty());
        assertTrue(repositorio.buscarPorId(null).isEmpty());
    }

    @Test
    void elHistorialSoloTraeLasDelEstudianteDeLaMasRecienteALaMasAntigua() {
        Tutoria vieja = repositorio.guardar(tutoria(1L, 2L, null, null, LocalDateTime.of(2026, 9, 1, 8, 0)));
        Tutoria nueva = repositorio.guardar(tutoria(1L, 3L, null, null, LocalDateTime.of(2026, 11, 1, 8, 0)));
        repositorio.guardar(tutoria(2L, 4L, null, null, LocalDateTime.of(2026, 11, 20, 8, 0)));

        assertEquals(List.of(nueva, vieja), repositorio.listarPorEstudiante(1L));
        assertTrue(repositorio.listarPorEstudiante(3L).isEmpty());
    }

    @Test
    void aIgualFechaPrimeroLaDeIdMayor() {
        LocalDateTime misma = LocalDateTime.of(2026, 11, 1, 8, 0);
        Tutoria primera = repositorio.guardar(tutoria(1L, 2L, null, null, misma));
        Tutoria segunda = repositorio.guardar(tutoria(1L, 3L, null, null, misma));

        assertEquals(List.of(segunda, primera), repositorio.listarPorEstudiante(1L));
    }

    @Test
    void filtraPorEstado() {
        Tutoria solicitada = repositorio.guardar(tutoria(1L, 2L, null, EstadoTutoria.SOLICITADA,
                LocalDateTime.of(2026, 11, 1, 8, 0)));
        Tutoria realizada = repositorio.guardar(tutoria(1L, 3L, null, EstadoTutoria.REALIZADA,
                LocalDateTime.of(2026, 10, 1, 8, 0)));

        assertEquals(List.of(solicitada), repositorio.listarPorEstudianteYEstado(1L, EstadoTutoria.SOLICITADA));
        assertEquals(List.of(realizada), repositorio.listarPorEstudianteYEstado(1L, EstadoTutoria.REALIZADA));
        assertTrue(repositorio.listarPorEstudianteYEstado(1L, EstadoTutoria.CANCELADA).isEmpty());
        assertEquals(List.of(solicitada, realizada), repositorio.listarPorEstudianteYEstado(1L, null));
    }
}
