package Servicio;

/**
 * Datos no válidos. El mensaje es apto para mostrarse al usuario.
 */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
