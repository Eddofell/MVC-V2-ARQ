package Datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Crea conexiones a una base MySQL con los datos recibidos. Hay una fábrica
 * por base (escritura, lectura y proyección). Los errores se propagan para
 * que quien llama decida qué hacer con ellos.
 */
public class FabricaConexionesMySQL implements FabricaConexiones {

    private final DatosConexion datos;

    public FabricaConexionesMySQL(DatosConexion datos) {
        this.datos = Objects.requireNonNull(datos);
    }

    @Override
    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(datos.getUrl(), datos.getUsuario(), datos.getContrasena());
    }
}
