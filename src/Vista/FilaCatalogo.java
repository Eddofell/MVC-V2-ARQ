package Vista;

/**
 * Una fila del catálogo tal como se muestra. La prepara el controlador, así
 * la vista no necesita conocer la regla de stock bajo.
 */
public final class FilaCatalogo {

    private final int id;
    private final String codigo;
    private final String nombre;
    private final double precio;
    private final int cantidad;
    private final boolean stockBajo;

    public FilaCatalogo(int id, String codigo, String nombre, double precio, int cantidad, boolean stockBajo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.stockBajo = stockBajo;
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public boolean isStockBajo() {
        return stockBajo;
    }
}
