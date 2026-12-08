package Datos;

/**
 * Se intentó guardar un producto con un código que ya existe.
 */
public class CodigoDuplicadoException extends DatosException {

    private final String codigo;

    public CodigoDuplicadoException(String codigo, Throwable causa) {
        super("Ya existe un producto con el código " + codigo, causa);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
