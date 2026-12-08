package Seguridad;

import Modelo.Permiso;

/**
 * El usuario actual no tiene permiso para la operación solicitada.
 */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(Permiso permiso) {
        super("No tiene permiso para " + permiso.name().toLowerCase() + " productos.");
    }
}
