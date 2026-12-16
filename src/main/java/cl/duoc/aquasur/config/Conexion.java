package cl.duoc.aquasur.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexion {
    private Conexion() {}

    public static Connection conectar() throws SQLException {
        Properties config = new Properties();
        Path archivo = Path.of("db.properties");
        if (Files.exists(archivo)) {
            try (InputStream entrada = Files.newInputStream(archivo)) {
                config.load(entrada);
            } catch (IOException e) {
                throw new SQLException("No se pudo leer db.properties.", e);
            }
        }
        String url = valor("DB_URL", config, "db.url", "jdbc:mysql://localhost:3306/aquasur_db?serverTimezone=UTC");
        String usuario = valor("DB_USER", config, "db.user", "root");
        String password = valor("DB_PASSWORD", config, "db.password", "");
        return DriverManager.getConnection(url, usuario, password);
    }

    private static String valor(String variable, Properties config, String clave, String porDefecto) {
        String env = System.getenv(variable);
        return env != null ? env : config.getProperty(clave, porDefecto);
    }
}
