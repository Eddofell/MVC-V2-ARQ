package Seguridad;

/**
 * No se pudo iniciar sesión. El mensaje es apto para mostrarse al usuario.
 */
public class AutenticacionException extends RuntimeException {

    public AutenticacionException(String mensaje) {
        super(mensaje);
    }
}
