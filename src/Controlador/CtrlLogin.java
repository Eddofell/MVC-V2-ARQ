package Controlador;

import Modelo.Usuario;
import Seguridad.AutenticacionException;
import Seguridad.Autenticador;
import Seguridad.SesionUsuario;
import Vista.VistaLogin;
import java.util.Arrays;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Coordina el inicio de sesión. Al autenticarse, guarda el usuario en la
 * sesión y ejecuta la acción recibida (abrir la pantalla principal).
 */
public class CtrlLogin {

    private static final Logger LOG = Logger.getLogger(CtrlLogin.class.getName());

    private final VistaLogin vista;
    private final Autenticador autenticador;
    private final SesionUsuario sesion;
    private final Runnable alIniciarSesion;

    public CtrlLogin(VistaLogin vista, Autenticador autenticador, SesionUsuario sesion, Runnable alIniciarSesion) {
        this.vista = Objects.requireNonNull(vista);
        this.autenticador = Objects.requireNonNull(autenticador);
        this.sesion = Objects.requireNonNull(sesion);
        this.alIniciarSesion = Objects.requireNonNull(alIniciarSesion);
    }

    public void iniciar() {
        vista.alIngresar(this::ingresar);
        vista.mostrar();
    }

    private void ingresar() {
        char[] contrasena = vista.getContrasena();
        try {
            Usuario usuario = autenticador.iniciarSesion(vista.getUsuario(), contrasena);
            sesion.iniciar(usuario);
            vista.cerrar();
            alIniciarSesion.run();
        } catch (AutenticacionException e) {
            vista.mostrarError(e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error al iniciar sesión", e);
            vista.mostrarError("Ocurrió un error al iniciar sesión.");
        } finally {
            Arrays.fill(contrasena, '\0');
            vista.limpiarContrasena();
        }
    }
}
