package Servicio;

import Modelo.Producto;

/**
 * CQRS, COMANDOS: operaciones que cambian productos. No consultan el
 * catálogo; los de inventario solo devuelven el resultado de su propio
 * cambio.
 */
public interface ServicioComandosProducto {

    void registrar(Producto producto);

    void modificar(Producto producto);

    void eliminar(int id);

    /**
     * Agrega unidades al inventario (por ejemplo, llegó mercancía).
     */
    ResultadoInventario agregarUnidades(int id, int unidades);

    /**
     * Quita unidades del inventario (simula una venta o compra de un
     * cliente). No permite quedar con existencia negativa.
     */
    ResultadoInventario quitarUnidades(int id, int unidades);

    /**
     * Pide más inventario al proveedor: suma la cantidad que indique la
     * política de inventario (aleatoria entre 10 y 20).
     */
    ResultadoInventario reabastecer(int id);
}
