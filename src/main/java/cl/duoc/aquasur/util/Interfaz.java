package cl.duoc.aquasur.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.SQLException;
import java.util.Locale;

public final class Interfaz {
    private Interfaz() {}

    public static void info(String texto) {
        alerta(Alert.AlertType.INFORMATION, "Operación realizada", texto);
    }

    public static void error(Exception e) {
        String mensaje;
        if (e instanceof SQLIntegrityConstraintViolationException) {
            mensaje = "No se pudo completar: hay un registro duplicado o una relación que debe respetarse. " + e.getMessage();
        } else if (e instanceof SQLException) {
            mensaje = "Error de base de datos. Verifique MySQL y la configuración. " + e.getMessage();
        } else if (e instanceof NumberFormatException) {
            mensaje = "Ingrese un número válido.";
        } else {
            mensaje = e.getMessage() == null ? "No se pudo completar la operación." : e.getMessage();
        }
        alerta(Alert.AlertType.ERROR, "No se pudo completar", mensaje);
    }

    public static boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar operación");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public static void detalle(String titulo, String contenido) {
        alerta(Alert.AlertType.INFORMATION, titulo, contenido);
    }

    private static void alerta(Alert.AlertType tipo, String titulo, String contenido) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.getDialogPane().setPrefWidth(480);
        alerta.showAndWait();
    }

    public static String moneda(long monto) {
        return moneda(BigDecimal.valueOf(monto));
    }

    public static String moneda(BigDecimal monto) {
        DecimalFormat formato = new DecimalFormat("#,##0.######", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CL")));
        return "$" + formato.format(monto);
    }
}
