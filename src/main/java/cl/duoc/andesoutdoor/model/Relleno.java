package cl.duoc.andesoutdoor.model;

/** Tipo de relleno de un saco de dormir. */
public enum Relleno {

    PLUMA("Pluma"),
    SINTETICO("Sintético");

    private final String descripcion;

    Relleno(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
