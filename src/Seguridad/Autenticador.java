package Seguridad;

import Modelo.Usuario;

/**
 * Verifica la identidad de un usuario.
 */
public interface Autenticador {

    /**
     * @throws AutenticacionException si las credenciales no son válidas o la
     * cuenta está bloqueada.
     */
    Usuario iniciarSesion(String nombreUsuario, char[] contrasena);
}
