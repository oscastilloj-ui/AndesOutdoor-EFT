package cl.duoc.andesoutdoor.model;

/**
 * Comportamiento de los equipos que se higienizan antes de volver al inventario.
 * Lo implementan Carpa y SacoDeDormir, cada una con su propio procedimiento.
 */
public interface Higienizable {

    /** @return descripción del procedimiento de limpieza del equipo. */
    String procedimientoLimpieza();
}
