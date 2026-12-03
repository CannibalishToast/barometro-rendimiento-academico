package co.edu.autonoma.barometro.service;

import co.edu.autonoma.barometro.dto.TutoriaRequest;
import co.edu.autonoma.barometro.dto.TutoriaResponse;
import co.edu.autonoma.barometro.exception.RecursoNoEncontradoException;
import co.edu.autonoma.barometro.exception.ReglaDeNegocioException;
import co.edu.autonoma.barometro.exception.SinPermisoException;
import co.edu.autonoma.barometro.model.EstadoTutoria;
import co.edu.autonoma.barometro.model.Materia;
import co.edu.autonoma.barometro.model.Tutoria;
import co.edu.autonoma.barometro.repository.AlertaRepository;
import co.edu.autonoma.barometro.repository.MateriaRepository;
import co.edu.autonoma.barometro.repository.TutoriaRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Solicitud de tutorías (RF-06), directamente para una materia o desde una alerta (RN-02).
 *
 * <p>Toda solicitud nace en SOLICITADA, nunca confirmada: los demás estados los asigna el
 * tutor cuando exista su rol. Si algo no es válido, no se guarda nada (CA-06.3, CA-06.5).
 */
@Service
public class TutoriaService {

    private static final Long ESTUDIANTE_PRUEBA_ID = 1L;

    private final MateriaRepository materiaRepository;
    private final AlertaRepository alertaRepository;
    private final TutoriaRepository tutoriaRepository;
    private final Clock reloj;

    public TutoriaService(MateriaRepository materiaRepository, AlertaRepository alertaRepository,
                          TutoriaRepository tutoriaRepository, Clock reloj) {
        this.materiaRepository = materiaRepository;
        this.alertaRepository = alertaRepository;
        this.tutoriaRepository = tutoriaRepository;
        this.reloj = reloj;
    }

    public TutoriaResponse solicitar(TutoriaRequest request) {
        Materia materia = materiaDelEstudiante(request.materiaId());
        verificarAlerta(request.alertaId(), materia.getId());

        Tutoria tutoria = new Tutoria(null, ESTUDIANTE_PRUEBA_ID, materia.getId(), request.alertaId(),
                request.motivo().strip(), EstadoTutoria.SOLICITADA, LocalDateTime.now(reloj));
        return aRespuesta(tutoriaRepository.guardar(tutoria), materia.getNombre());
    }

    private Materia materiaDelEstudiante(Long materiaId) {
        Materia materia = materiaRepository.buscarPorId(materiaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La materia no existe."));
        if (!ESTUDIANTE_PRUEBA_ID.equals(materia.getIdEstudiante())) {
            throw new SinPermisoException("Solo el estudiante dueño de la materia puede solicitar tutorías.");
        }
        return materia;
    }

    // Sin alerta es válido. Si viene, debe existir y ser de la misma materia (RN-02)
    private void verificarAlerta(Long alertaId, Long materiaId) {
        if (alertaId == null) {
            return;
        }
        boolean esDeLaMateria = alertaRepository.buscarPorId(alertaId)
                .filter(alerta -> materiaId.equals(alerta.getIdMateria()))
                .isPresent();
        if (!esDeLaMateria) {
            throw new ReglaDeNegocioException("La alerta no corresponde a esa materia.");
        }
    }

    private TutoriaResponse aRespuesta(Tutoria tutoria, String nombreMateria) {
        return new TutoriaResponse(tutoria.getId(), tutoria.getIdMateria(), nombreMateria,
                tutoria.getIdAlerta(), tutoria.getMotivo(), tutoria.getEstado().name(),
                tutoria.getFechaSolicitud());
    }
}
