package cl.duoc.andesoutdoor.model;

/**
 * Saco de dormir. Tarifa diaria: $3.500, más $2.000 si la temperatura de confort es bajo 0 °C,
 * más $1.000 si el relleno es de pluma.
 */
public class SacoDeDormir extends ArriendoEquipo implements Higienizable {

    public static final String TIPO = "Saco de dormir";
    public static final String PREFIJO = "SAC";
    public static final int STOCK_MAXIMO = 10;
    public static final int CONFORT_MINIMO = -25;
    public static final int CONFORT_MAXIMO = 15;

    private static final int TARIFA_BASE = 3500;
    private static final int RECARGO_BAJO_CERO = 2000;
    private static final int RECARGO_PLUMA = 1000;

    private int temperaturaConfort;
    private Relleno relleno;

    public SacoDeDormir(String codigo, String marca, String modelo, int dias, Cliente cliente,
                        int temperaturaConfort, Relleno relleno) {
        super(PREFIJO, codigo, marca, modelo, dias, cliente);
        setTemperaturaConfort(temperaturaConfort);
        setRelleno(relleno);
    }

    public int getTemperaturaConfort() {
        return temperaturaConfort;
    }

    public void setTemperaturaConfort(int temperaturaConfort) {
        this.temperaturaConfort = validarRango(temperaturaConfort, CONFORT_MINIMO, CONFORT_MAXIMO,
                "La temperatura de confort debe estar entre -25 y 15 °C.");
    }

    public Relleno getRelleno() {
        return relleno;
    }

    public void setRelleno(Relleno relleno) {
        if (relleno == null) {
            throw new IllegalArgumentException("Selecciona el relleno del saco de dormir.");
        }
        this.relleno = relleno;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularTarifaDiaria() {
        int tarifa = TARIFA_BASE;
        if (temperaturaConfort < 0) {
            tarifa += RECARGO_BAJO_CERO;
        }
        if (relleno == Relleno.PLUMA) {
            tarifa += RECARGO_PLUMA;
        }
        return tarifa;
    }

    @Override
    public int getStockMaximo() {
        return STOCK_MAXIMO;
    }

    @Override
    public String getDetalle() {
        return "Confort " + temperaturaConfort + " °C, " + relleno.toString().toLowerCase();
    }

    @Override
    public String procedimientoLimpieza() {
        String secado = (relleno == Relleno.PLUMA)
                ? "secar a baja temperatura con pelotas de tenis para esponjar la pluma"
                : "secar a baja temperatura o al aire libre";
        return "Airear el saco por 24 horas, revisar cierre y costuras, lavar en ciclo delicado con detergente "
                + "específico para equipo outdoor y " + secado + ".";
    }
}
