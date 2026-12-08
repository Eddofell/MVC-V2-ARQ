package Controlador;

import Modelo.Permiso;
import Modelo.Producto;
import Seguridad.AccesoDenegadoException;
import Seguridad.Autorizador;
import Seguridad.SesionUsuario;
import Servicio.ServicioComandosProducto;
import Servicio.ServicioConsultasProducto;
import Servicio.ValidacionException;
import Vista.FormularioProducto;
import Vista.VistaProducto;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Coordina la pantalla de productos con los servicios. No conoce Swing ni
 * SQL: depende solo de interfaces que recibe por constructor. Siguiendo CQRS,
 * los botones que cambian datos usan el servicio de comandos y la búsqueda
 * usa el servicio de consultas.
 *
 * @author MRoblesDev
 */
public class CtrlProducto {

    private static final Logger LOG = Logger.getLogger(CtrlProducto.class.getName());

    private final VistaProducto vista;
    private final ServicioComandosProducto comandos;
    private final ServicioConsultasProducto consultas;
    private final ConvertidorProducto convertidor;
    private final Autorizador autorizador;
    private final SesionUsuario sesion;
    private final Runnable abrirCatalogo;

    /**
     * @param abrirCatalogo acción que abre la ventana del catálogo. Se recibe
     * como Runnable para que este controlador no dependa de CtrlCatalogo.
     */
    public CtrlProducto(VistaProducto vista, ServicioComandosProducto comandos,
            ServicioConsultasProducto consultas, ConvertidorProducto convertidor,
            Autorizador autorizador, SesionUsuario sesion, Runnable abrirCatalogo) {
        this.vista = Objects.requireNonNull(vista);
        this.comandos = Objects.requireNonNull(comandos);
        this.consultas = Objects.requireNonNull(consultas);
        this.convertidor = Objects.requireNonNull(convertidor);
        this.autorizador = Objects.requireNonNull(autorizador);
        this.sesion = Objects.requireNonNull(sesion);
        this.abrirCatalogo = Objects.requireNonNull(abrirCatalogo);
    }

    public void iniciar() {
        vista.alGuardar(() -> ejecutar(this::guardar));
        vista.alModificar(() -> ejecutar(this::modificar));
        vista.alEliminar(() -> ejecutar(this::eliminar));
        vista.alBuscar(() -> ejecutar(this::buscar));
        vista.alLimpiar(vista::limpiar);
        vista.alMostrarCatalogo(abrirCatalogo);

        vista.habilitarAcciones(
                autorizador.puede(Permiso.REGISTRAR),
                autorizador.puede(Permiso.MODIFICAR),
                autorizador.puede(Permiso.ELIMINAR));
        sesion.usuarioActual().ifPresent(usuario -> vista.mostrarUsuario(usuario.toString()));
        vista.mostrar();
    }

    private void guardar() {
        Producto producto = convertidor.aProductoNuevo(vista.leerFormulario());
        comandos.registrar(producto);
        vista.mostrarMensaje("Registro guardado");
        vista.limpiar();
    }

    private void modificar() {
        Producto producto = convertidor.aProductoExistente(vista.leerFormulario());
        comandos.modificar(producto);
        vista.mostrarMensaje("Registro modificado");
        vista.limpiar();
    }

    private void eliminar() {
        FormularioProducto formulario = vista.leerFormulario();
        int id = convertidor.leerId(formulario);
        if (!vista.confirmar("¿Eliminar el producto " + formulario.getCodigo() + "?")) {
            return;
        }
        comandos.eliminar(id);
        vista.mostrarMensaje("Registro eliminado");
        vista.limpiar();
    }

    private void buscar() {
        Optional<Producto> producto = consultas.buscarPorCodigo(vista.leerFormulario().getCodigo());
        if (producto.isPresent()) {
            vista.mostrarProducto(producto.get());
        } else {
            vista.mostrarMensaje("No se encontró el registro");
            vista.limpiar();
        }
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (ValidacionException | AccesoDenegadoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error en la operación de productos", e);
            vista.mostrarError("Ocurrió un error al acceder a los datos. Intente de nuevo.");
        }
    }
}
