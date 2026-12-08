package Seguridad;

import Modelo.Usuario;
import java.util.Optional;

/**
 * Guarda el usuario que inició sesión.
 *
 * PATRÓN SINGLETON: en una aplicación de escritorio hay una sola sesión, así
 * que solo debe existir una instancia. Se usa el idioma "Initialization-on-
 * demand holder": la JVM crea la instancia de forma perezosa y segura entre
 * hilos la primera vez que se llama a getInstancia(), sin usar synchronized.
 *
 * Solo la raíz de composición (CRUDMVC) llama a getInstancia(); las demás
 * clases la reciben por constructor, así se conserva la inyección de
 * dependencias.
 */
public final class SesionUsuario {

    private Usuario usuario;

    private SesionUsuario() {
    }

    private static final class Contenedor {

        private static final SesionUsuario INSTANCIA = new SesionUsuario();
    }

    public static SesionUsuario getInstancia() {
        return Contenedor.INSTANCIA;
    }

    public synchronized void iniciar(Usuario usuario) {
        this.usuario = usuario;
    }

    public synchronized void cerrar() {
        this.usuario = null;
    }

    public synchronized Optional<Usuario> usuarioActual() {
        return Optional.ofNullable(usuario);
    }

    public synchronized String nombreUsuario() {
        return usuario == null ? "anonimo" : usuario.getNombreUsuario();
    }
}
