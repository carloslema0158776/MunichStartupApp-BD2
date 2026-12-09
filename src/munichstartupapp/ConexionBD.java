package munichstartupapp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    public static Connection conectar() throws SQLException {
        String url = System.getenv().getOrDefault("MUNICH_DB_URL", "jdbc:postgresql://localhost:5432/Startup_DW");
        String usuario = System.getenv().getOrDefault("MUNICH_DB_USER", "postgres");
        String contrasena = System.getenv("MUNICH_DB_PASSWORD");
        if (contrasena == null || contrasena.isBlank()) {
            throw new SQLException("Define MUNICH_DB_PASSWORD antes de iniciar la aplicación.");
        }
        return DriverManager.getConnection(url, usuario, contrasena);
    }
}
