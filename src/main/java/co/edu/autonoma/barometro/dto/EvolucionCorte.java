package co.edu.autonoma.barometro.dto;

/**
 * Un corte completo dentro de la evolución de una materia (RF-08).
 *
 * @param nota             nota del corte redondeada a un decimal (art. 39)
 * @param promedioHastaAqui promedio ponderado de los cortes completos hasta este, con 2 decimales
 */
public record EvolucionCorte(Integer corte, Double peso, Double nota, Double promedioHastaAqui) {
}
