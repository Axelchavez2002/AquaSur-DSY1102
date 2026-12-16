package cl.duoc.aquasur.config;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection conexion = Conexion.conectar()) {
            System.out.println("Conectado a MySQL. Base de datos: " + conexion.getCatalog());
        } catch (SQLException e) {
            System.err.println("No se pudo conectar: " + e.getMessage());
        }
    }
}
