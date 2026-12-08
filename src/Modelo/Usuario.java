package Modelo;

import java.util.Objects;

/**
 * Usuario del sistema. Solo guarda el hash de la contraseña, nunca la
 * contraseña en texto plano.
 */
public final class Usuario {

    private final int id;
    private final String nombreUsuario;
    private final String hashContrasena;
    private final Rol rol;
    private final boolean activo;

    public Usuario(int id, String nombreUsuario, String hashContrasena, Rol rol, boolean activo) {
        this.id = id;
        this.nombreUsuario = Objects.requireNonNull(nombreUsuario);
        this.hashContrasena = Objects.requireNonNull(hashContrasena);
        this.rol = Objects.requireNonNull(rol);
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getHashContrasena() {
        return hashContrasena;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    @Override
    public String toString() {
        return nombreUsuario + " (" + rol + ")";
    }
}
