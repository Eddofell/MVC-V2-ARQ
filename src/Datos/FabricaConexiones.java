package Datos;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstracción para obtener conexiones a la base de datos.
 */
public interface FabricaConexiones {

    Connection obtenerConexion() throws SQLException;
}
