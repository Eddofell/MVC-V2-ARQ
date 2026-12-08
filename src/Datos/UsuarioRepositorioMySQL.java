package Datos;

import Modelo.Rol;
import Modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

/**
 * Lee usuarios de la tabla `usuario` en MySQL.
 */
public class UsuarioRepositorioMySQL implements UsuarioRepositorio {

    private static final String SQL_BUSCAR_POR_NOMBRE
            = "SELECT id, nombre_usuario, hash_contrasena, rol, activo FROM usuario WHERE nombre_usuario = ?";

    private final FabricaConexiones conexiones;

    public UsuarioRepositorioMySQL(FabricaConexiones conexiones) {
        this.conexiones = Objects.requireNonNull(conexiones);
    }

    @Override
    public Optional<Usuario> buscarPorNombre(String nombreUsuario) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Usuario(
                        rs.getInt("id"),
                        rs.getString("nombre_usuario"),
                        rs.getString("hash_contrasena"),
                        Rol.valueOf(rs.getString("rol")),
                        rs.getBoolean("activo")));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo consultar el usuario", e);
        }
    }
}
