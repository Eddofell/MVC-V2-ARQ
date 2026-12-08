package Servicio;

import java.util.Objects;
import java.util.Random;

/**
 * Stock bajo: menos de {@code minimo} unidades. Reabastecimiento: un número
 * aleatorio de unidades entre {@code pedidoMinimo} y {@code pedidoMaximo},
 * ambos incluidos, que simula lo que envía el proveedor.
 *
 * El generador aleatorio se recibe por constructor (inyección de
 * dependencias) para poder usar uno con semilla fija en las pruebas.
 */
public class PoliticaInventarioAleatoria implements PoliticaInventario {

    private final Random aleatorio;
    private final int minimo;
    private final int pedidoMinimo;
    private final int pedidoMaximo;

    public PoliticaInventarioAleatoria(Random aleatorio, int minimo, int pedidoMinimo, int pedidoMaximo) {
        if (minimo < 0 || pedidoMinimo < 1 || pedidoMaximo < pedidoMinimo) {
            throw new IllegalArgumentException("Rangos de inventario inválidos");
        }
        this.aleatorio = Objects.requireNonNull(aleatorio);
        this.minimo = minimo;
        this.pedidoMinimo = pedidoMinimo;
        this.pedidoMaximo = pedidoMaximo;
    }

    @Override
    public boolean esStockBajo(int cantidad) {
        return cantidad < minimo;
    }

    @Override
    public int getMinimo() {
        return minimo;
    }

    @Override
    public int unidadesAPedir() {
        return pedidoMinimo + aleatorio.nextInt(pedidoMaximo - pedidoMinimo + 1);
    }
}
