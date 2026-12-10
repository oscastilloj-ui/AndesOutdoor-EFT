package cl.duoc.andesoutdoor.model;

/**
 * Carpa. Tarifa diaria: $6.000, más $1.500 por cada persona de capacidad sobre 2,
 * más $3.000 si es de invierno.
 */
public class Carpa extends ArriendoEquipo implements Higienizable {

    public static final String TIPO = "Carpa";
    public static final String PREFIJO = "CAR";
    public static final int STOCK_MAXIMO = 8;
    public static final int CAPACIDAD_MINIMA = 1;
    public static final int CAPACIDAD_MAXIMA = 8;

    private static final int TARIFA_BASE = 6000;
    private static final int PERSONAS_INCLUIDAS = 2;
    private static final int RECARGO_POR_PERSONA = 1500;
    private static final int RECARGO_INVIERNO = 3000;

    private int capacidadPersonas;
    private Temporada temporada;

    public Carpa(String codigo, String marca, String modelo, int dias, Cliente cliente,
                 int capacidadPersonas, Temporada temporada) {
        super(PREFIJO, codigo, marca, modelo, dias, cliente);
        setCapacidadPersonas(capacidadPersonas);
        setTemporada(temporada);
    }

    public int getCapacidadPersonas() {
        return capacidadPersonas;
    }

    public void setCapacidadPersonas(int capacidadPersonas) {
        this.capacidadPersonas = validarRango(capacidadPersonas, CAPACIDAD_MINIMA, CAPACIDAD_MAXIMA,
                "La capacidad de la carpa debe estar entre 1 y 8 personas.");
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public void setTemporada(Temporada temporada) {
        if (temporada == null) {
            throw new IllegalArgumentException("Selecciona la temporada de la carpa.");
        }
        this.temporada = temporada;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularTarifaDiaria() {
        int tarifa = TARIFA_BASE;
        tarifa += RECARGO_POR_PERSONA * Math.max(0, capacidadPersonas - PERSONAS_INCLUIDAS);
        if (temporada == Temporada.INVIERNO) {
            tarifa += RECARGO_INVIERNO;
        }
        return tarifa;
    }

    @Override
    public int getStockMaximo() {
        return STOCK_MAXIMO;
    }

    @Override
    public String getDetalle() {
        return capacidadPersonas + " personas, " + temporada.toString().toLowerCase();
    }

    @Override
    public String procedimientoLimpieza() {
        return "Armar la carpa, aspirar el interior, lavar el toldo y el piso con agua tibia y jabón neutro, "
                + "revisar cierres y costuras, y dejarla secar completamente a la sombra antes de guardarla.";
    }
}
