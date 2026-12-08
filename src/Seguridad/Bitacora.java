package Seguridad;

/**
 * Registro de auditoría: quién hizo qué y cuándo.
 */
public interface Bitacora {

    void registrar(String usuario, String accion, String detalle);
}
