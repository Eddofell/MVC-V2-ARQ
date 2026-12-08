package Servicio;

import Datos.ProyeccionProducto;
import Datos.RepositorioComandosProducto;
import Modelo.Producto;
import java.util.List;
import java.util.Objects;

/**
 * Reconstruye la base de lectura a partir de la base de escritura (fuente de
 * verdad). Se ejecuta al iniciar la aplicación para corregir cualquier
 * diferencia que haya quedado entre las dos bases.
 */
public class SincronizadorLectura {

    private final RepositorioComandosProducto fuente;
    private final ProyeccionProducto proyeccion;

    public SincronizadorLectura(RepositorioComandosProducto fuente, ProyeccionProducto proyeccion) {
        this.fuente = Objects.requireNonNull(fuente);
        this.proyeccion = Objects.requireNonNull(proyeccion);
    }

    /**
     * @return la cantidad de productos copiados a la base de lectura.
     */
    public int sincronizar() {
        List<Producto> productos = fuente.listarTodos();
        proyeccion.reconstruir(productos);
        return productos.size();
    }
}
