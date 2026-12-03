package co.edu.autonoma.barometro.repository;

import co.edu.autonoma.barometro.model.EstadoTutoria;
import co.edu.autonoma.barometro.model.Tutoria;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repositorio en memoria de solicitudes de tutoría (RF-06 y RF-07). Sin base de
 * datos en este sprint.
 *
 * <p>No valida reglas de negocio: Backend valida la solicitud y, si la rechaza, no
 * llama a {@link #guardar(Tutoria)}, así no se guarda nada (CA-06.3, CA-06.5).</p>
 */
@Repository
public class TutoriaRepository {

    /** De la más reciente a la más antigua; a igual fecha, la de id mayor primero. */
    private static final Comparator<Tutoria> MAS_RECIENTE_PRIMERO =
            Comparator.comparing(Tutoria::getFechaSolicitud,
                            Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(Tutoria::getId, Comparator.reverseOrder());

    private final Map<Long, Tutoria> tutorias = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    /**
     * Guarda la tutoría. Si no tiene id le asigna uno incremental; si no tiene estado
     * queda SOLICITADA y, si no tiene fecha de solicitud, se pone la fecha y hora
     * actual (CA-06.4).
     */
    public Tutoria guardar(Tutoria tutoria) {
        if (tutoria == null) {
            throw new IllegalArgumentException("No se puede guardar una tutoría vacía.");
        }
        if (tutoria.getId() == null) {
            tutoria.setId(secuencia.incrementAndGet());
        }
        if (tutoria.getEstado() == null) {
            tutoria.setEstado(EstadoTutoria.SOLICITADA);
        }
        if (tutoria.getFechaSolicitud() == null) {
            tutoria.setFechaSolicitud(LocalDateTime.now());
        }
        tutorias.put(tutoria.getId(), tutoria);
        return tutoria;
    }

    /** Vacío si la tutoría no existe. */
    public Optional<Tutoria> buscarPorId(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(tutorias.get(id));
    }

    /** Historial de un estudiante, de la más reciente a la más antigua (CA-07.1, CA-07.3). */
    public List<Tutoria> listarPorEstudiante(Long idEstudiante) {
        return tutorias.values().stream()
                .filter(t -> Objects.equals(t.getIdEstudiante(), idEstudiante))
                .sorted(MAS_RECIENTE_PRIMERO)
                .toList();
    }

    /**
     * Historial de un estudiante filtrado por estado (filtro ?estado= de GET /api/tutorias,
     * CA-07.2). Con estado null trae todas.
     */
    public List<Tutoria> listarPorEstudianteYEstado(Long idEstudiante, EstadoTutoria estado) {
        return listarPorEstudiante(idEstudiante).stream()
                .filter(t -> estado == null || t.getEstado() == estado)
                .toList();
    }
}
