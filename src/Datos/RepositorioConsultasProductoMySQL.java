package Datos;

import Modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Consultas sobre la tabla `producto_lectura` de la base de lectura
 * (tienda_v2_lectura). Se conecta con un usuario que solo tiene SELECT.
 */
public class RepositorioConsultasProductoMySQL implements RepositorioConsultasProducto {

    private static final String SQL_BUSCAR_POR_CODIGO
            = "SELECT id, codigo, nombre, precio, cantidad FROM producto_lectura WHERE codigo = ?";

    // CHAR_LENGTH primero para que los códigos numéricos queden 1, 2, ..., 10
    // y no 1, 10, 11, ..., 2.
    private static final String SQL_LISTAR
            = "SELECT id, codigo, nombre, precio, cantidad FROM producto_lectura ORDER BY CHAR_LENGTH(codigo), codigo";

    private final FabricaConexiones conexiones;

    public RepositorioConsultasProductoMySQL(FabricaConexiones conexiones) {
        this.conexiones = Objects.requireNonNull(conexiones);
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(MapeoProducto.desde(rs)) : Optional.<Producto>empty();
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo buscar el producto", e);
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
            throw new DatosException("No se pudo obtener el catálogo", e);
        }
    }
}
