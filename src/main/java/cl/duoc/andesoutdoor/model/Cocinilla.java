package cl.duoc.andesoutdoor.model;

/**
 * Cocinilla de camping. Tarifa diaria: $2.500, más $1.000 por cada quemador adicional al primero.
 * No es higienizable (no implementa Higienizable).
 */
public class Cocinilla extends ArriendoEquipo {

    public static final String TIPO = "Cocinilla";
    public static final String PREFIJO = "COC";
    public static final int STOCK_MAXIMO = 6;
    public static final int QUEMADORES_MINIMO = 1;
    public static final int QUEMADORES_MAXIMO = 4;

    private static final int TARIFA_BASE = 2500;
    private static final int RECARGO_QUEMADOR_ADICIONAL = 1000;

    private int cantidadQuemadores;
    private Combustible combustible;

    public Cocinilla(String codigo, String marca, String modelo, int dias, Cliente cliente,
                     int cantidadQuemadores, Combustible combustible) {
        super(PREFIJO, codigo, marca, modelo, dias, cliente);
        setCantidadQuemadores(cantidadQuemadores);
        setCombustible(combustible);
    }

    public int getCantidadQuemadores() {
        return cantidadQuemadores;
    }

    public void setCantidadQuemadores(int cantidadQuemadores) {
        this.cantidadQuemadores = validarRango(cantidadQuemadores, QUEMADORES_MINIMO, QUEMADORES_MAXIMO,
                "La cantidad de quemadores debe estar entre 1 y 4.");
    }

    public Combustible getCombustible() {
        return combustible;
    }

    public void setCombustible(Combustible combustible) {
        if (combustible == null) {
            throw new IllegalArgumentException("Selecciona el combustible de la cocinilla.");
        }
        this.combustible = combustible;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularTarifaDiaria() {
        return TARIFA_BASE + RECARGO_QUEMADOR_ADICIONAL * (cantidadQuemadores - 1);
    }

    @Override
    public int getStockMaximo() {
        return STOCK_MAXIMO;
    }

    @Override
    public String getDetalle() {
        return cantidadQuemadores + (cantidadQuemadores == 1 ? " quemador, " : " quemadores, ")
                + combustible.toString().toLowerCase();
    }
}
