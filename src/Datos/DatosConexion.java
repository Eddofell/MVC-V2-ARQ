package Datos;

import java.util.Objects;

/**
 * URL y credenciales de una conexión a MySQL.
 */
public final class DatosConexion {

    private final String url;
    private final String usuario;
    private final String contrasena;

    public DatosConexion(String url, String usuario, String contrasena) {
        this.url = Objects.requireNonNull(url);
        this.usuario = Objects.requireNonNull(usuario);
        this.contrasena = Objects.requireNonNull(contrasena);
    }

    // Getters de paquete: solo la capa de datos necesita las credenciales.
    String getUrl() {
        return url;
    }

    String getUsuario() {
        return usuario;
    }

    String getContrasena() {
        return contrasena;
    }

    @Override
    public String toString() {
        return "DatosConexion{url=" + url + ", usuario=" + usuario + "}";
    }
}
