package Servicio;

import Modelo.Producto;

/**
 * Reglas de negocio de un producto. Coinciden con las restricciones de la
 * tabla `producto` para dar mensajes claros antes de llegar a la base.
 */
public class ValidadorProducto {

    private static final int MAX_CODIGO = 20;
    private static final int MAX_NOMBRE = 50;
    private static final double MAX_PRECIO = 99999999.99; // DECIMAL(10,2)
    private static final int MAX_UNIDADES_POR_AJUSTE = 10000;

    public void validar(Producto producto) {
        if (producto == null) {
            throw new ValidacionException("No hay datos del producto.");
        }
        validarCodigo(producto.getCodigo());

        String nombre = producto.getNombre();
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre es obligatorio.");
        }
        if (nombre.length() > MAX_NOMBRE) {
            throw new ValidacionException("El nombre admite como máximo " + MAX_NOMBRE + " caracteres.");
        }

        Double precio = producto.getPrecio();
        if (precio == null || precio.isNaN() || precio.isInfinite()) {
            throw new ValidacionException("El precio no es válido.");
        }
        if (precio < 0 || precio > MAX_PRECIO) {
            throw new ValidacionException("El precio debe estar entre 0 y " + MAX_PRECIO + ".");
        }

        if (producto.getCantidad() < 0) {
            throw new ValidacionException("La cantidad no puede ser negativa.");
        }
    }

    public void validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("El código es obligatorio.");
        }
        if (codigo.length() > MAX_CODIGO) {
            throw new ValidacionException("El código admite como máximo " + MAX_CODIGO + " caracteres.");
        }
    }

    /**
     * Unidades de una compra, venta o ajuste de inventario.
     */
    public void validarUnidades(int unidades) {
        if (unidades < 1 || unidades > MAX_UNIDADES_POR_AJUSTE) {
            throw new ValidacionException("Las unidades deben estar entre 1 y " + MAX_UNIDADES_POR_AJUSTE + ".");
        }
    }
}
