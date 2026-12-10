package cl.duoc.andesoutdoor.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    // =====================================================================
    // EP3: completa los datos de conexión de tu laboratorio.
    //
    //   Formato de URL según el motor:
    //     MySQL  -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    //     Oracle -> jdbc:oracle:thin:@<servidor>:<puerto>/<servicio>
    // =====================================================================
    private static final String URL = System.getenv().getOrDefault("ANDES_DB_URL", "jdbc:mysql://localhost:3306/andes_outdoor?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=3000");
    private static final String USUARIO = System.getenv("ANDES_DB_USER");
    private static final String CLAVE = System.getenv().getOrDefault("ANDES_DB_PASSWORD", "");

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
