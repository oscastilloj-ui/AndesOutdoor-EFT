package cl.duoc.andesoutdoor.model;

/** Temporada para la que está diseñada una carpa. */
public enum Temporada {

    VERANO("Verano"),
    TRES_ESTACIONES("Tres estaciones"),
    INVIERNO("Invierno");

    private final String descripcion;

    Temporada(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
