package Servicio;

import Modelo.Producto;
import java.util.Objects;

/**
 * Resultado de un comando de inventario: el producto con su nueva existencia
 * y cuántas unidades cambiaron. El comando devuelve solo lo que él mismo
 * escribió; así la alerta de stock bajo no depende de que la base de lectura
 * ya esté actualizada (consistencia eventual de CQRS).
 */
public final class ResultadoInventario {

    private final Producto producto;
    private final int cambio;

    public ResultadoInventario(Producto producto, int cambio) {
        this.producto = Objects.requireNonNull(producto);
        this.cambio = cambio;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCambio() {
        return cambio;
    }
}
