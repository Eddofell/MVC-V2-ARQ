package Seguridad;

import Modelo.Permiso;
import java.util.Objects;

/**
 * Autoriza según los permisos del rol del usuario en sesión. Sin sesión no
 * se permite nada.
 */
public class AutorizadorPorRol implements Autorizador {

    private final SesionUsuario sesion;

    public AutorizadorPorRol(SesionUsuario sesion) {
        this.sesion = Objects.requireNonNull(sesion);
    }

    @Override
    public boolean puede(Permiso permiso) {
        return sesion.usuarioActual()
                .map(usuario -> usuario.isActivo() && usuario.getRol().tiene(permiso))
                .orElse(false);
    }

    @Override
    public void exigir(Permiso permiso) {
        if (!puede(permiso)) {
            throw new AccesoDenegadoException(permiso);
        }
    }
}
