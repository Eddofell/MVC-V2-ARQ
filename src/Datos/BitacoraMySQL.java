package Datos;

import Seguridad.Bitacora;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Guarda los eventos de la bitácora en la tabla `bitacora`. Si la bitácora
 * falla, se registra en el log de la aplicación pero no se interrumpe la
 * operación del usuario.
 */
public class BitacoraMySQL implements Bitacora {

    private static final Logger LOG = Logger.getLogger(BitacoraMySQL.class.getName());
    private static final String SQL_INSERTAR
            = "INSERT INTO bitacora (usuario, accion, detalle) VALUES (?, ?, ?)";

    private final FabricaConexiones conexiones;

    public BitacoraMySQL(FabricaConexiones conexiones) {
        this.conexiones = Objects.requireNonNull(conexiones);
    }

    @Override
    public void registrar(String usuario, String accion, String detalle) {
        try (Connection con = conexiones.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, recortar(usuario, 30));
            ps.setString(2, recortar(accion, 30));
            ps.setString(3, recortar(detalle, 255));
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "No se pudo escribir en la bitácora: " + accion, e);
        }
    }

    private static String recortar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
