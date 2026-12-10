package cl.duoc.andesoutdoor.service;

/**
 * Se lanza cuando una operación incumple una regla del negocio
 * (código repetido, límite de arriendos por cliente, capacidad por tipo, orden de estados).
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
