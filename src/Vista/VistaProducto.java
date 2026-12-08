package Vista;

import Modelo.Producto;

/**
 * Contrato de la pantalla de productos. El controlador solo conoce esta
 * interfaz, no los componentes Swing.
 */
public interface VistaProducto {

    FormularioProducto leerFormulario();

    void mostrarProducto(Producto producto);

    void limpiar();

    void mostrarMensaje(String mensaje);

    void mostrarError(String mensaje);

    boolean confirmar(String pregunta);

    void mostrarUsuario(String descripcion);

    void habilitarAcciones(boolean registrar, boolean modificar, boolean eliminar);

    void alGuardar(Runnable accion);

    void alModificar(Runnable accion);

    void alEliminar(Runnable accion);

    void alBuscar(Runnable accion);

    void alLimpiar(Runnable accion);

    void alMostrarCatalogo(Runnable accion);

    void mostrar();
}
