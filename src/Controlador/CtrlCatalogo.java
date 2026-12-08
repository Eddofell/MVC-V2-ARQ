package Controlador;

import Modelo.Permiso;
import Modelo.Producto;
import Seguridad.AccesoDenegadoException;
import Seguridad.Autorizador;
import Servicio.PoliticaInventario;
import Servicio.ResultadoInventario;
import Servicio.ServicioComandosProducto;
import Servicio.ServicioConsultasProducto;
import Servicio.ValidacionException;
import Vista.FilaCatalogo;
import Vista.VistaCatalogo;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Coordina la ventana del catálogo:
 * <ul>
 * <li>Mostrar todos los productos (consulta, base de lectura).</li>
 * <li>Agregar o quitar unidades (comandos, base de escritura).</li>
 * <li>Caso de uso "alerta de stock bajo": si tras un movimiento quedan menos
 * unidades que el mínimo, avisa al usuario y le ofrece pedir más inventario
 * (entre 10 y 20 unidades al azar, según la política de inventario).</li>
 * </ul>
 */
public class CtrlCatalogo {

    private static final Logger LOG = Logger.getLogger(CtrlCatalogo.class.getName());

    private final VistaCatalogo vista;
    private final ServicioComandosProducto comandos;
    private final ServicioConsultasProducto consultas;
    private final PoliticaInventario politica;
    private final Autorizador autorizador;

    public CtrlCatalogo(VistaCatalogo vista, ServicioComandosProducto comandos,
            ServicioConsultasProducto consultas, PoliticaInventario politica, Autorizador autorizador) {
        this.vista = Objects.requireNonNull(vista);
        this.comandos = Objects.requireNonNull(comandos);
        this.consultas = Objects.requireNonNull(consultas);
        this.politica = Objects.requireNonNull(politica);
        this.autorizador = Objects.requireNonNull(autorizador);
    }

    /**
     * Conecta los eventos una sola vez. La ventana se abre después con
     * {@link #abrir()}.
     */
    public void iniciar() {
        vista.alQuitar(() -> ejecutar(this::quitar));
        vista.alAgregar(() -> ejecutar(this::agregar));
        vista.alPedirInventario(() -> ejecutar(this::pedirSeleccionado));
        vista.alActualizar(() -> ejecutar(() -> recargar(idSeleccionado())));
        vista.alSeleccionar(this::actualizarBotonPedido);
        vista.habilitarAjustes(puedeModificar());
        vista.habilitarPedido(false);
    }

    /**
     * Muestra la ventana con los datos más recientes.
     */
    public void abrir() {
        ejecutar(() -> recargar(idSeleccionado()));
        vista.mostrar();
    }

    private void quitar() {
        FilaCatalogo fila = exigirSeleccion();
        ResultadoInventario resultado = comandos.quitarUnidades(fila.getId(), vista.unidades());
        despuesDeMovimiento(resultado, "Se vendieron/quitaron");
    }

    private void agregar() {
        FilaCatalogo fila = exigirSeleccion();
        ResultadoInventario resultado = comandos.agregarUnidades(fila.getId(), vista.unidades());
        despuesDeMovimiento(resultado, "Se agregaron");
    }

    private void pedirSeleccionado() {
        pedirInventario(exigirSeleccion().getId());
    }

    private void despuesDeMovimiento(ResultadoInventario resultado, String verbo) {
        Producto producto = resultado.getProducto();
        recargar(producto.getId());
        vista.mostrarMovimiento(verbo + " " + Math.abs(resultado.getCambio()) + " de "
                + producto.getNombre() + ". Existencia: " + producto.getCantidad());
        revisarStockBajo(producto);
    }

    /**
     * Caso de uso: alerta de stock bajo. Se decide con el resultado del
     * propio comando, no con la base de lectura.
     */
    private void revisarStockBajo(Producto producto) {
        if (!politica.esStockBajo(producto.getCantidad())) {
            return;
        }
        boolean pedir = vista.alertarStockBajo(aFila(producto), politica.getMinimo(), puedeModificar());
        if (pedir) {
            pedirInventario(producto.getId());
        }
    }

    private void pedirInventario(int id) {
        ResultadoInventario resultado = comandos.reabastecer(id);
        Producto producto = resultado.getProducto();
        recargar(id);
        vista.mostrarMovimiento("Pedido recibido: +" + resultado.getCambio() + " de "
                + producto.getNombre() + ". Existencia: " + producto.getCantidad());
        vista.mostrarMensaje("Se pidieron " + resultado.getCambio() + " unidades de "
                + producto.getNombre() + ".\nExistencia actual: " + producto.getCantidad() + " unidades.");
    }

    private void recargar(int idSeleccion) {
        List<FilaCatalogo> filas = new ArrayList<>();
        for (Producto producto : consultas.listarCatalogo()) {
            filas.add(aFila(producto));
        }
        vista.mostrarCatalogo(filas, politica.getMinimo());
        if (idSeleccion >= 0) {
            vista.seleccionar(idSeleccion);
        }
        actualizarBotonPedido();
    }

    private void actualizarBotonPedido() {
        Optional<FilaCatalogo> fila = vista.filaSeleccionada();
        vista.habilitarPedido(puedeModificar() && fila.isPresent() && fila.get().isStockBajo());
    }

    private FilaCatalogo exigirSeleccion() {
        Optional<FilaCatalogo> fila = vista.filaSeleccionada();
        if (!fila.isPresent()) {
            throw new ValidacionException("Seleccione un producto de la tabla.");
        }
        return fila.get();
    }

    private int idSeleccionado() {
        Optional<FilaCatalogo> fila = vista.filaSeleccionada();
        return fila.isPresent() ? fila.get().getId() : -1;
    }

    private FilaCatalogo aFila(Producto p) {
        double precio = p.getPrecio() == null ? 0 : p.getPrecio();
        return new FilaCatalogo(p.getId(), p.getCodigo(), p.getNombre(), precio, p.getCantidad(),
                politica.esStockBajo(p.getCantidad()));
    }

    private boolean puedeModificar() {
        return autorizador.puede(Permiso.MODIFICAR);
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (ValidacionException | AccesoDenegadoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error en el catálogo", e);
            vista.mostrarError("Ocurrió un error al acceder a los datos. Intente de nuevo.");
        }
    }
}
