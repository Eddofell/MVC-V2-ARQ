package Seguridad;

import Modelo.Permiso;

/**
 * Decide si el usuario actual puede realizar una operación.
 */
public interface Autorizador {

    boolean puede(Permiso permiso);

    /**
     * @throws AccesoDenegadoException si el usuario actual no tiene el permiso.
     */
    void exigir(Permiso permiso);
}
