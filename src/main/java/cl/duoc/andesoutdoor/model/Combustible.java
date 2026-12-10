package cl.duoc.andesoutdoor.model;

/** Combustible que usa una cocinilla. */
public enum Combustible {

    GAS("Gas"),
    BENCINA("Bencina"),
    ALCOHOL("Alcohol");

    private final String descripcion;

    Combustible(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
