package Servicio;

import Modelo.Producto;
import java.util.List;
import java.util.Optional;

/**
 * CQRS, CONSULTAS: operaciones que solo leen productos. No cambian nada.
 */
public interface ServicioConsultasProducto {

    Optional<Producto> buscarPorCodigo(String codigo);

    /**
     * Todos los productos con su código, nombre, precio y cantidad.
     */
    List<Producto> listarCatalogo();
}
