package Vista;

/**
 * Texto capturado en el formulario de productos, tal como lo escribió el
 * usuario. La conversión a números la hace el controlador.
 */
public final class FormularioProducto {

    private final String id;
    private final String codigo;
    private final String nombre;
    private final String precio;
    private final String cantidad;

    public FormularioProducto(String id, String codigo, String nombre, String precio, String cantidad) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    public String getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPrecio() {
        return precio;
    }

    public String getCantidad() {
        return cantidad;
    }
}
