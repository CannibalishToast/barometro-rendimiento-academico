package co.edu.autonoma.barometro.service;

import co.edu.autonoma.barometro.dto.EvolucionCorte;
import co.edu.autonoma.barometro.dto.EvolucionPromedioResponse;
import co.edu.autonoma.barometro.exception.RecursoNoEncontradoException;
import co.edu.autonoma.barometro.exception.SinPermisoException;
import co.edu.autonoma.barometro.model.Materia;
import co.edu.autonoma.barometro.model.Nota;
import co.edu.autonoma.barometro.repository.MateriaRepository;
import co.edu.autonoma.barometro.repository.NotaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Evolución del promedio de una materia, corte por corte (RF-08).
 *
 * <p>Solo entran los cortes que suman 100% (RF-04, CA-08.4): un corte a medias daría un
 * promedio engañoso. El promedio usa los pesos del art. 37 (30, 35 y 35) y se divide por
 * el peso de los cortes que ya entraron, así no baja por lo que todavía no se evalúa.
 */
@Service
public class EvolucionService {

    private static final Long ESTUDIANTE_PRUEBA_ID = 1L;
    private static final double PORCENTAJE_COMPLETO = 100.0;
    private static final double TOLERANCIA = 0.000001;

    private final MateriaRepository materiaRepository;
    private final NotaRepository notaRepository;

    public EvolucionService(MateriaRepository materiaRepository, NotaRepository notaRepository) {
        this.materiaRepository = materiaRepository;
        this.notaRepository = notaRepository;
    }

    public EvolucionPromedioResponse consultar(Long materiaId) {
        Materia materia = materiaDelEstudiante(materiaId);

        List<EvolucionCorte> cortes = new ArrayList<>();
        double puntos = 0;
        double pesoEvaluado = 0;
        // Los cortes llegan en orden (1, 2, 3)
        for (Map.Entry<Integer, List<Nota>> grupo
                : notaRepository.listarPorMateriaAgrupadasPorCorte(materiaId).entrySet()) {
            int corte = grupo.getKey();
            if (notaRepository.sumaPorcentajes(materiaId, corte) < PORCENTAJE_COMPLETO - TOLERANCIA) {
                continue;
            }
            double peso = CalculadoraRiesgo.pesoDe(corte);
            double nota = CalculadoraRiesgo.redondearUnDecimal(EstadoMateriaService.notaDelCorte(grupo.getValue()));
            puntos += nota * peso;
            pesoEvaluado += peso;
            cortes.add(new EvolucionCorte(corte, peso, nota, dosDecimales(puntos / pesoEvaluado)));
        }
        return new EvolucionPromedioResponse(materiaId, materia.getNombre(), cortes, EstadoMateriaService.AVISO);
    }

    private Materia materiaDelEstudiante(Long materiaId) {
        Materia materia = materiaRepository.buscarPorId(materiaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La materia no existe."));
        if (!ESTUDIANTE_PRUEBA_ID.equals(materia.getIdEstudiante())) {
            throw new SinPermisoException("Solo el estudiante dueño de la materia puede consultar su evolución.");
        }
        return materia;
    }

    // El promedio no se aproxima a un decimal (art. 39, parágrafo 1)
    private double dosDecimales(double valor) {
        return Math.round(valor * 100 + TOLERANCIA) / 100.0;
    }
}
