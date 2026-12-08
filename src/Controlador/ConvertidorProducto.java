package Controlador;

import Modelo.Producto;
import Servicio.ValidacionException;
import Vista.FormularioProducto;

/**
 * Convierte el texto del formulario en un Producto. Si algún número no se
 * puede leer, lanza ValidacionException con un mensaje claro en lugar de
 * dejar escapar NumberFormatException.
 */
public class ConvertidorProducto {

    public Producto aProductoNuevo(FormularioProducto formulario) {
        Producto producto = new Producto();
        producto.setCodigo(texto(formulario.getCodigo()));
        producto.setNombre(texto(formulario.getNombre()));
        producto.setPrecio(leerPrecio(formulario.getPrecio()));
        producto.setCantidad(leerCantidad(formulario.getCantidad()));
        return producto;
    }

    public Producto aProductoExistente(FormularioProducto formulario) {
        Producto producto = aProductoNuevo(formulario);
        producto.setId(leerId(formulario));
        return producto;
    }

    public int leerId(FormularioProducto formulario) {
        String id = texto(formulario.getId());
        if (id.isEmpty()) {
            throw new ValidacionException("Primero busque el producto por su código.");
        }
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            throw new ValidacionException("Primero busque el producto por su código.");
        }
    }

    private static Double leerPrecio(String valor) {
        try {
            return Double.parseDouble(texto(valor).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El precio debe ser un número, por ejemplo 15.50");
        }
    }

    private static int leerCantidad(String valor) {
        try {
            return Integer.parseInt(texto(valor));
        } catch (NumberFormatException e) {
            throw new ValidacionException("La cantidad debe ser un número entero, por ejemplo 10");
        }
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
