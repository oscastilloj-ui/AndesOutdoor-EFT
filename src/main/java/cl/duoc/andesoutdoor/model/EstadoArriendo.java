package cl.duoc.andesoutdoor.model;

/**
 * Estados de un arriendo, en el orden en que se recorren:
 * Reservado, Retirado y Devuelto. No se puede saltar ni retroceder.
 */
public enum EstadoArriendo {

    RESERVADO(1, "Reservado"),
    RETIRADO(2, "Retirado"),
    DEVUELTO(3, "Devuelto");

    private final int id;
    private final String descripcion;

    EstadoArriendo(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** @return true si es el último estado (no tiene siguiente). */
    public boolean esFinal() {
        return this == DEVUELTO;
    }

    /** @return el estado que sigue en el orden Reservado, Retirado, Devuelto. */
    public EstadoArriendo siguiente() {
        if (esFinal()) {
            throw new IllegalStateException("El arriendo ya fue devuelto; no tiene un estado siguiente.");
        }
        return values()[ordinal() + 1];
    }

    public static EstadoArriendo desdeId(int id) {
        for (EstadoArriendo e : values()) {
            if (e.id == id) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de arriendo desconocido: " + id);
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
