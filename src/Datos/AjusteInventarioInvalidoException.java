package Datos;

/**
 * El ajuste dejaría la existencia de un producto fuera de rango (por debajo
 * de cero o por encima del máximo que admite la columna).
 */
public class AjusteInventarioInvalidoException extends DatosException {

    private final int disponible;

    public AjusteInventarioInvalidoException(int disponible) {
        super("La existencia quedaría fuera de rango (disponible: " + disponible + ")", null);
        this.disponible = disponible;
    }

    public int getDisponible() {
        return disponible;
    }
}
