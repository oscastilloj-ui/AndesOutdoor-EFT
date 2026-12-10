package cl.duoc.andesoutdoor.model;

/**
 * Datos comunes de todo arriendo de equipo de Andes Outdoor.
 * El código tiene el formato PREFIJO-0000 (CAR-0012, SAC-0105) y no se puede cambiar
 * una vez registrado: no existe un set para él.
 * Costo total = tarifa diaria x días; cada tipo define su tarifa diaria.
 */
public abstract class ArriendoEquipo {

    public static final int DIAS_MINIMO = 1;
    public static final int DIAS_MAXIMO = 30;
    public static final int MAX_ARRIENDOS_POR_CLIENTE = 3;

    private final String codigo;
    private String marca;
    private String modelo;
    private int dias;
    private Cliente cliente;
    private EstadoArriendo estado = EstadoArriendo.RESERVADO;

    protected ArriendoEquipo(String prefijo, String codigo, String marca, String modelo,
                             int dias, Cliente cliente) {
        this.codigo = validarCodigo(prefijo, codigo);
        setMarca(marca);
        setModelo(modelo);
        setDias(dias);
        setCliente(cliente);
    }

    private static String validarCodigo(String prefijo, String codigo) {
        String limpio = (codigo == null) ? "" : codigo.trim().toUpperCase();
        if (!limpio.matches(prefijo + "-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato " + prefijo + "-0000 (prefijo del tipo, guion y cuatro dígitos).");
        }
        return limpio;
    }

    /** Valida que un número esté dentro de un rango; si no, lanza IllegalArgumentException con el mensaje. */
    protected static int validarRango(int valor, int minimo, int maximo, String mensaje) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        this.dias = validarRango(dias, DIAS_MINIMO, DIAS_MAXIMO,
                "Los días de arriendo deben estar entre 1 y 30.");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El arriendo debe pertenecer a un cliente.");
        }
        this.cliente = cliente;
    }

    public EstadoArriendo getEstado() {
        return estado;
    }

    /** Asigna directamente un estado (uso de la capa de datos al reconstruir el arriendo). */
    public void setEstado(EstadoArriendo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    /** Pasa al estado siguiente (Reservado, Retirado, Devuelto). */
    public void avanzarEstado() {
        this.estado = estado.siguiente();
    }

    /** Costo total del arriendo = tarifa diaria x días. */
    public final int calcularCostoTotal() {
        return calcularTarifaDiaria() * dias;
    }

    /** @return tipo de equipo: "Carpa", "Saco de dormir" o "Cocinilla". */
    public abstract String getTipo();

    /** @return tarifa diaria en pesos, con los recargos propios del tipo. */
    public abstract int calcularTarifaDiaria();

    /** @return cantidad máxima de equipos de este tipo en arriendo a la vez (sin contar devueltos). */
    public abstract int getStockMaximo();

    /** @return resumen de los datos propios del tipo, para mostrar en la tabla. */
    public abstract String getDetalle();
}
