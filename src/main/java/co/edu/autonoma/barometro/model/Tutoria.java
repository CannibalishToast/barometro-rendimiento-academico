package co.edu.autonoma.barometro.model;

import java.time.LocalDateTime;

/**
 * Solicitud de tutoría de un estudiante para una materia (RF-06), según el contrato
 * del Sprint 3.
 *
 * <p>Clase Java simple, sin anotaciones JPA: en este sprint los datos viven en
 * memoria. El id lo asigna {@code TutoriaRepository} al guardar.</p>
 *
 * <p>Si la solicitud nace de una alerta, guarda su id para saber qué alerta la
 * originó (RN-02); si se pide directamente desde la materia, idAlerta queda en null.
 * Backend valida que la materia exista, que el motivo no esté vacío y que la alerta
 * sea de la misma materia antes de guardar (CA-06.3).</p>
 */
public class Tutoria {

    private Long id;
    private Long idEstudiante;
    private Long idMateria;
    private Long idAlerta;
    private String motivo;
    private EstadoTutoria estado;
    private LocalDateTime fechaSolicitud;

    public Tutoria() {
    }

    public Tutoria(Long id, Long idEstudiante, Long idMateria, Long idAlerta, String motivo,
                   EstadoTutoria estado, LocalDateTime fechaSolicitud) {
        this.id = id;
        this.idEstudiante = idEstudiante;
        this.idMateria = idMateria;
        this.idAlerta = idAlerta;
        this.motivo = motivo;
        this.estado = estado;
        this.fechaSolicitud = fechaSolicitud;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(Long idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public Long getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(Long idMateria) {
        this.idMateria = idMateria;
    }

    public Long getIdAlerta() {
        return idAlerta;
    }

    public void setIdAlerta(Long idAlerta) {
        this.idAlerta = idAlerta;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public EstadoTutoria getEstado() {
        return estado;
    }

    public void setEstado(EstadoTutoria estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }
}
