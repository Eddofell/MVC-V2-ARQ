package Datos;

import Modelo.Usuario;
import java.util.Optional;

/**
 * Consulta de usuarios para la autenticación.
 */
public interface UsuarioRepositorio {

    Optional<Usuario> buscarPorNombre(String nombreUsuario);
}
