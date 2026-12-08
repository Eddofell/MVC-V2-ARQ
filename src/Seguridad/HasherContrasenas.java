package Seguridad;

/**
 * Genera y verifica hashes de contraseñas.
 */
public interface HasherContrasenas {

    String generarHash(char[] contrasena);

    boolean verificar(char[] contrasena, String hashGuardado);
}
