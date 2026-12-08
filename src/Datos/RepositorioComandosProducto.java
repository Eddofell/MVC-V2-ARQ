package Datos;

import Modelo.Producto;
import java.util.List;
import java.util.Optional;

/**
 * CQRS, lado de COMANDOS: cambia los productos en la base de escritura, que
 * es la fuente de verdad.
 */
public interface RepositorioComandosProducto {

    /**
     * @return el id generado para el producto.
     */
    int registrar(Producto producto, String autor);

    /**
     * @return false si no existe un producto con ese id.
     */
    boolean modificar(Producto producto, String autor);

    /**
     * @return false si no existe un producto con ese id.
     */
    boolean eliminar(int id);

    /**
     * Suma (cambio positivo) o resta (cambio negativo) unidades a la
     * existencia de un producto de forma atómica.
     *
     * @return el producto con la nueva existencia, o vacío si no existe.
     * @throws AjusteInventarioInvalidoException si la existencia quedaría
     * negativa o fuera de rango.
     */
    Optional<Producto> ajustarCantidad(int id, int cambio, String autor);

    /**
     * Todos los productos de la fuente de verdad. Lo usa el sincronizador
     * para reconstruir la base de lectura.
     */
    List<Producto> listarTodos();
}
