package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionBD() {
        url = configuracion("CLUB_DB_URL", "jdbc:mysql://localhost:3306/club_robles");
        usuario = configuracion("CLUB_DB_USUARIO", "root");
        clave = configuracion("CLUB_DB_CLAVE", "GabriMySQLPOO3364");
    }

    private String configuracion(String nombre, String valorPorDefecto) {
        String valor = System.getenv(nombre);
        return valor == null ? valorPorDefecto : valor;
    }

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }
}
