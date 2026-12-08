package Datos;

import Modelo.Producto;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Convierte una fila de resultados en un Producto. Lo comparten los
 * repositorios de comandos y de consultas.
 */
final class MapeoProducto {

    private MapeoProducto() {
    }

    static Producto desde(ResultSet rs) throws SQLException {
        Producto producto = new Producto();
        producto.setId(rs.getInt("id"));
        producto.setCodigo(rs.getString("codigo"));
        producto.setNombre(rs.getString("nombre"));
        producto.setPrecio(rs.getDouble("precio"));
        producto.setCantidad(rs.getInt("cantidad"));
        return producto;
    }
}
