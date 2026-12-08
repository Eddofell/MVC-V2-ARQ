package Datos;

import Modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Comandos sobre la tabla `producto` de la base de escritura (tienda_v2).
 */
public class RepositorioComandosProductoMySQL implements RepositorioComandosProducto {

    private static final String SQL_INSERTAR
            = "INSERT INTO producto (codigo, nombre, precio, cantidad, creado_por) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR
            = "UPDATE producto SET codigo = ?, nombre = ?, precio = ?, cantidad = ?, modificado_por = ? WHERE id = ?";
    private static final String SQL_ELIMINAR
            = "DELETE FROM producto WHERE id = ?";
    private static final String SQL_BLOQUEAR
            = "SELECT id, codigo, nombre, precio, cantidad FROM producto WHERE id = ? FOR UPDATE";
    private static final String SQL_CAMBIAR_CANTIDAD
            = "UPDATE producto SET cantidad = ?, modificado_por = ? WHERE id = ?";
    private static final String SQL_LISTAR
            = "SELECT id, codigo, nombre, precio, cantidad FROM producto";

    private final FabricaConexiones conexiones;

    public RepositorioComandosProductoMySQL(FabricaConexiones conexiones) {
        this.conexiones = Objects.requireNonNull(conexiones);
    }

    @Override
    public int registrar(Producto producto, String autor) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setDouble(3, producto.getPrecio());
            ps.setInt(4, producto.getCantidad());
            ps.setString(5, autor);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (!llaves.next()) {
                    throw new DatosException("MySQL no devolvió el id del producto", null);
                }
                return llaves.getInt(1);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new CodigoDuplicadoException(producto.getCodigo(), e);
        } catch (SQLException e) {
            throw new DatosException("No se pudo registrar el producto", e);
        }
    }

    @Override
    public boolean modificar(Producto producto, String autor) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setDouble(3, producto.getPrecio());
            ps.setInt(4, producto.getCantidad());
            ps.setString(5, autor);
            ps.setInt(6, producto.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new CodigoDuplicadoException(producto.getCodigo(), e);
        } catch (SQLException e) {
            throw new DatosException("No se pudo modificar el producto", e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatosException("No se pudo eliminar el producto", e);
        }
    }

    @Override
    public List<Producto> listarTodos() {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
                ResultSet rs = ps.executeQuery()) {
            List<Producto> productos = new ArrayList<>();
            while (rs.next()) {
                productos.add(MapeoProducto.desde(rs));
            }
            return productos;
        } catch (SQLException e) {
            throw new DatosException("No se pudieron listar los productos", e);
        }
    }

    /**
     * Bloquea la fila (SELECT ... FOR UPDATE) dentro de una transacción para
     * que dos ajustes simultáneos no se pisen ni dejen existencia negativa.
     */
    @Override
    public Optional<Producto> ajustarCantidad(int id, int cambio, String autor) {
        try (Connection con = conexiones.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                Optional<Producto> resultado = ajustarEnTransaccion(con, id, cambio, autor);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo ajustar el inventario", e);
        }
    }

    private static Optional<Producto> ajustarEnTransaccion(Connection con, int id, int cambio, String autor)
            throws SQLException {
        Producto producto;
        try (PreparedStatement ps = con.prepareStatement(SQL_BLOQUEAR)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                producto = MapeoProducto.desde(rs);
            }
        }
        long nueva = (long) producto.getCantidad() + cambio;
        if (nueva < 0 || nueva > Integer.MAX_VALUE) {
            throw new AjusteInventarioInvalidoException(producto.getCantidad());
        }
        try (PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_CANTIDAD)) {
            ps.setInt(1, (int) nueva);
            ps.setString(2, autor);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
        producto.setCantidad((int) nueva);
        return Optional.of(producto);
    }
}
