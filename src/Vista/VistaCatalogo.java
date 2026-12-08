package Vista;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de la ventana del catálogo. El controlador solo conoce esta
 * interfaz, no la tabla ni los diálogos de Swing.
 */
public interface VistaCatalogo {

    /**
     * Muestra todas las filas y cuántas tienen stock bajo.
     *
     * @param minimo unidades por debajo de las cuales hay stock bajo.
     */
    void mostrarCatalogo(List<FilaCatalogo> filas, int minimo);

    Optional<FilaCatalogo> filaSeleccionada();

    /**
     * Vuelve a seleccionar un producto después de recargar la tabla.
     */
    void seleccionar(int id);

    /**
     * Unidades escritas por el usuario para agregar o quitar.
     */
    int unidades();

    void habilitarAjustes(boolean habilitado);

    void habilitarPedido(boolean habilitado);

    void mostrarMovimiento(String descripcion);

    /**
     * Alerta de stock bajo.
     *
     * @param puedePedir si se muestra el botón "Pedir más inventario".
     * @return true si el usuario eligió pedir más inventario.
     */
    boolean alertarStockBajo(FilaCatalogo fila, int minimo, boolean puedePedir);

    void mostrarMensaje(String mensaje);

    void mostrarError(String mensaje);

    void alAgregar(Runnable accion);

    void alQuitar(Runnable accion);

    void alPedirInventario(Runnable accion);

    void alActualizar(Runnable accion);

    void alSeleccionar(Runnable accion);

    void mostrar();
}
