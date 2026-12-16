package cl.duoc.aquasur.model;

import java.util.Locale;

public final class Validacion {
    private Validacion() {}

    public static String obligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Ingrese " + campo + ".");
        }
        String texto = valor.trim();
        if (texto.length() > maximo) {
            throw new IllegalArgumentException(campo + " admite hasta " + maximo + " caracteres.");
        }
        return texto;
    }

    public static String rut(String rut) {
        if (rut == null || !rut.matches("[0-9]{7,8}-[0-9kK]")) {
            throw new IllegalArgumentException("RUT inválido. Use 12345678-K, sin puntos ni espacios.");
        }
        return rut.toUpperCase(Locale.ROOT);
    }

    public static String correo(String correo) {
        String valor = obligatorio(correo, "correo electrónico", 150);
        if (!valor.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Ingrese un correo electrónico válido.");
        }
        return valor;
    }

    public static String codigo(String codigo) {
        return obligatorio(codigo, "código de orden", 30).toUpperCase(Locale.ROOT);
    }
}
