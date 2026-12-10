package cl.duoc.andesoutdoor.model;

import java.util.Objects;

/**
 * Cliente de la tienda. Un cliente puede tener varios arriendos
 * (hasta ArriendoEquipo.MAX_ARRIENDOS_POR_CLIENTE); la relación se guarda en el arriendo.
 * El RUT se almacena normalizado (sin puntos, con guion y dígito verificador), por ejemplo 12345678-5.
 */
public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = normalizarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        String limpio = nombreCompleto.trim().replaceAll("\\s+", " ");
        if (!limpio.contains(" ")) {
            throw new IllegalArgumentException("Ingresa el nombre completo (nombre y apellido).");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    /**
     * Valida un RUT chileno (largo, formato y dígito verificador módulo 11) y lo devuelve
     * normalizado: sin puntos, con guion y la K en mayúscula.
     */
    public static String normalizarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = rut.replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}-?[0-9K]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-5 (con dígito verificador).");
        }
        limpio = limpio.replace("-", "");
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != dv) {
            throw new IllegalArgumentException("El RUT no es válido: el dígito verificador no coincide.");
        }
        return cuerpo + "-" + dv;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Cliente otro && rut.equals(otro.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
