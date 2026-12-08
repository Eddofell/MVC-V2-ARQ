package Servicio;

/**
 * Reglas de inventario: cuándo una existencia es baja y cuántas unidades se
 * piden al reabastecer. Es una interfaz para poder cambiar la regla (o usar
 * una fija en pruebas) sin tocar los servicios ni el controlador.
 */
public interface PoliticaInventario {

    /**
     * @return true si la cantidad está por debajo del mínimo.
     */
    boolean esStockBajo(int cantidad);

    /**
     * Mínimo de unidades por debajo del cual se avisa de stock bajo.
     */
    int getMinimo();

    /**
     * @return cuántas unidades pedir en un reabastecimiento.
     */
    int unidadesAPedir();
}
