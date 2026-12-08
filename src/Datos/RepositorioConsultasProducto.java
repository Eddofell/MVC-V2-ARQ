package Datos;

import Modelo.Producto;
import java.util.List;
import java.util.Optional;

/**
 * CQRS, lado de CONSULTAS: solo lee productos de la base de lectura.
 */
public interface RepositorioConsultasProducto {

    Optional<Producto> buscarPorCodigo(String codigo);

    /**
     * Todos los productos ordenados por código (catálogo).
     */
    List<Producto> listarTodos();
}
