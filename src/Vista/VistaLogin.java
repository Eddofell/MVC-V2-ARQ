package Vista;

/**
 * Contrato de la pantalla de inicio de sesión.
 */
public interface VistaLogin {

    String getUsuario();

    /**
     * Devuelve una copia de la contraseña. Quien la recibe debe borrarla al
     * terminar de usarla.
     */
    char[] getContrasena();

    void limpiarContrasena();

    void mostrarError(String mensaje);

    void alIngresar(Runnable accion);

    void mostrar();

    void cerrar();
}
