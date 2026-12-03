package co.edu.autonoma.barometro.service;

import co.edu.autonoma.barometro.dto.EvolucionCorte;
import co.edu.autonoma.barometro.dto.EvolucionPromedioResponse;
import co.edu.autonoma.barometro.exception.RecursoNoEncontradoException;
import co.edu.autonoma.barometro.exception.SinPermisoException;
import co.edu.autonoma.barometro.model.Materia;
import co.edu.autonoma.barometro.model.Nota;
import co.edu.autonoma.barometro.repository.MateriaRepository;
import co.edu.autonoma.barometro.repository.NotaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvolucionServiceTest {

    private NotaRepository notaRepository;
    private EvolucionService service;
    private Long materiaId;
    private Long materiaAjenaId;

    @BeforeEach
    void preparar() {
        MateriaRepository materiaRepository = new MateriaRepository();
        notaRepository = new NotaRepository();
        service = new EvolucionService(materiaRepository, notaRepository);
        materiaId = materiaRepository.guardar(materia(1L, "Álgebra Lineal")).getId();
        materiaAjenaId = materiaRepository.guardar(materia(2L, "Física")).getId();
    }

    private Materia materia(Long idEstudiante, String nombre) {
        return new Materia(null, idEstudiante, nombre, "Profe",
                List.of("Lunes"), LocalTime.of(8, 0), LocalTime.of(10, 0), "Salón 1");
    }

    private void nota(int corte, double valor, double porcentaje) {
        notaRepository.guardar(new Nota(null, materiaId, corte, "Parcial", valor, porcentaje, null));
    }

    @Test
    void muestraCadaCorteConSuPesoYElPromedioHastaAhi() {
        nota(1, 4.0, 100);
        nota(2, 3.0, 100);
        nota(3, 2.0, 100);

        EvolucionPromedioResponse evolucion = service.consultar(materiaId);

        // Corte 2: (4.0×30 + 3.0×35) / 65 = 3.46. Corte 3: (120 + 105 + 70) / 100 = 2.95
        assertEquals(List.of(
                new EvolucionCorte(1, 30.0, 4.0, 4.0),
                new EvolucionCorte(2, 35.0, 3.0, 3.46),
                new EvolucionCorte(3, 35.0, 2.0, 2.95)), evolucion.cortes());
        assertEquals("Álgebra Lineal", evolucion.materia());
        assertEquals(EstadoMateriaService.AVISO, evolucion.aviso());
    }

    @Test
    void laNotaDelCorteSeRedondeaAUnDecimal() {
        nota(1, 3.5, 60);
        nota(1, 2.25, 40);

        // 3.5×60% + 2.25×40% = 3.0
        assertEquals(List.of(new EvolucionCorte(1, 30.0, 3.0, 3.0)), service.consultar(materiaId).cortes());

        nota(2, 2.95, 100);
        assertEquals(3.0, service.consultar(materiaId).cortes().get(1).nota());
    }

    @Test
    void elCorteAMediasNoEntra() {
        nota(1, 4.0, 100);
        nota(2, 1.0, 60);

        assertEquals(List.of(new EvolucionCorte(1, 30.0, 4.0, 4.0)), service.consultar(materiaId).cortes());
    }

    @Test
    void siFaltaUnCorteIntermedioSePromediaSoloLoCompleto() {
        nota(1, 4.0, 100);
        nota(2, 1.0, 60);
        nota(3, 3.0, 100);

        assertEquals(List.of(
                new EvolucionCorte(1, 30.0, 4.0, 4.0),
                new EvolucionCorte(3, 35.0, 3.0, 3.46)), service.consultar(materiaId).cortes());
    }

    @Test
    void sinNotasLaListaVaVacia() {
        assertTrue(service.consultar(materiaId).cortes().isEmpty());
    }

    @Test
    void materiaQueNoExisteLanzaNoEncontrado() {
        assertThrows(RecursoNoEncontradoException.class, () -> service.consultar(99L));
    }

    @Test
    void materiaDeOtroEstudianteLanzaSinPermiso() {
        SinPermisoException error = assertThrows(SinPermisoException.class,
                () -> service.consultar(materiaAjenaId));

        assertEquals("Solo el estudiante dueño de la materia puede consultar su evolución.", error.getMessage());
    }
}
