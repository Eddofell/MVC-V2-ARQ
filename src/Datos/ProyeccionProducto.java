package Datos;

import Modelo.Producto;
import java.util.List;

/**
 * CQRS, sincronización: copia los cambios de la base de escritura a la base
 * de lectura.
 */
public interface ProyeccionProducto {

    /** Inserta o actualiza el producto en la base de lectura. */
    void guardar(Producto producto);

    void eliminar(int id);

    /** Reemplaza todo el contenido de la base de lectura. */
    void reconstruir(List<Producto> productos);
}
