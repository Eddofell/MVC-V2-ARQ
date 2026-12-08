package Datos;

import Modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * Mantiene la tabla `producto_lectura` (base tienda_v2_lectura) igual a la
 * tabla `producto` de la base de escritura.
 */
public class ProyeccionProductoMySQL implements ProyeccionProducto {

    private static final String SQL_GUARDAR
            = "INSERT INTO producto_lectura (id, codigo, nombre, precio, cantidad) VALUES (?, ?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE codigo = VALUES(codigo), nombre = VALUES(nombre), "
            + "precio = VALUES(precio), cantidad = VALUES(cantidad)";
    private static final String SQL_ELIMINAR = "DELETE FROM producto_lectura WHERE id = ?";
    private static final String SQL_VACIAR = "DELETE FROM producto_lectura";

    private final FabricaConexiones conexiones;

    public ProyeccionProductoMySQL(FabricaConexiones conexiones) {
        this.conexiones = Objects.requireNonNull(conexiones);
    }

    @Override
    public void guardar(Producto producto) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_GUARDAR)) {
            asignar(ps, producto);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("No se pudo actualizar la base de lectura", e);
        }
    }

    @Override
    public void eliminar(int id) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("No se pudo actualizar la base de lectura", e);
        }
    }

    @Override
    public void reconstruir(List<Producto> productos) {
        try (Connection con = conexiones.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement vaciar = con.prepareStatement(SQL_VACIAR);
                    PreparedStatement insertar = con.prepareStatement(SQL_GUARDAR)) {
                vaciar.executeUpdate();
                for (Producto producto : productos) {
                    asignar(insertar, producto);
                    insertar.addBatch();
                }
                insertar.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo reconstruir la base de lectura", e);
        }
    }

    private static void asignar(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setInt(1, producto.getId());
        ps.setString(2, producto.getCodigo());
        ps.setString(3, producto.getNombre());
        ps.setDouble(4, producto.getPrecio());
        ps.setInt(5, producto.getCantidad());
    }
}
