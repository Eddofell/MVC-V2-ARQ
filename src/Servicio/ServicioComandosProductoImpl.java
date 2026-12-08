package Servicio;

import Datos.AjusteInventarioInvalidoException;
import Datos.CodigoDuplicadoException;
import Datos.DatosException;
import Datos.ProyeccionProducto;
import Datos.RepositorioComandosProducto;
import Modelo.Permiso;
import Modelo.Producto;
import Seguridad.Autorizador;
import Seguridad.Bitacora;
import Seguridad.SesionUsuario;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ejecuta cada comando en orden: autorización, validación, escritura en la
 * base de escritura, actualización de la base de lectura y bitácora.
 *
 * Si la base de lectura no se puede actualizar, el comando no se pierde (ya
 * está guardado en la fuente de verdad): se registra en el log y la base de
 * lectura se corrige en la siguiente sincronización.
 */
public class ServicioComandosProductoImpl implements ServicioComandosProducto {

    private static final Logger LOG = Logger.getLogger(ServicioComandosProductoImpl.class.getName());

    private final RepositorioComandosProducto repositorio;
    private final ProyeccionProducto proyeccion;
    private final ValidadorProducto validador;
    private final Autorizador autorizador;
    private final Bitacora bitacora;
    private final SesionUsuario sesion;
    private final PoliticaInventario politica;

    public ServicioComandosProductoImpl(RepositorioComandosProducto repositorio, ProyeccionProducto proyeccion,
            ValidadorProducto validador, Autorizador autorizador, Bitacora bitacora, SesionUsuario sesion,
            PoliticaInventario politica) {
        this.repositorio = Objects.requireNonNull(repositorio);
        this.proyeccion = Objects.requireNonNull(proyeccion);
        this.validador = Objects.requireNonNull(validador);
        this.autorizador = Objects.requireNonNull(autorizador);
        this.bitacora = Objects.requireNonNull(bitacora);
        this.sesion = Objects.requireNonNull(sesion);
        this.politica = Objects.requireNonNull(politica);
    }

    @Override
    public void registrar(Producto producto) {
        autorizador.exigir(Permiso.REGISTRAR);
        validador.validar(producto);
        try {
            producto.setId(repositorio.registrar(producto, sesion.nombreUsuario()));
        } catch (CodigoDuplicadoException e) {
            throw new ValidacionException(e.getMessage() + ".");
        }
        proyectar(() -> proyeccion.guardar(producto), "registrar " + producto.getCodigo());
        bitacora.registrar(sesion.nombreUsuario(), "REGISTRAR", "Producto " + producto.getCodigo());
    }

    @Override
    public void modificar(Producto producto) {
        autorizador.exigir(Permiso.MODIFICAR);
        validador.validar(producto);
        boolean modificado;
        try {
            modificado = repositorio.modificar(producto, sesion.nombreUsuario());
        } catch (CodigoDuplicadoException e) {
            throw new ValidacionException(e.getMessage() + ".");
        }
        if (!modificado) {
            throw new ValidacionException("El producto ya no existe.");
        }
        proyectar(() -> proyeccion.guardar(producto), "modificar id=" + producto.getId());
        bitacora.registrar(sesion.nombreUsuario(), "MODIFICAR",
                "Producto id=" + producto.getId() + " codigo=" + producto.getCodigo());
    }

    @Override
    public void eliminar(int id) {
        autorizador.exigir(Permiso.ELIMINAR);
        if (!repositorio.eliminar(id)) {
            throw new ValidacionException("El producto ya no existe.");
        }
        proyectar(() -> proyeccion.eliminar(id), "eliminar id=" + id);
        bitacora.registrar(sesion.nombreUsuario(), "ELIMINAR", "Producto id=" + id);
    }

    @Override
    public ResultadoInventario agregarUnidades(int id, int unidades) {
        autorizador.exigir(Permiso.MODIFICAR);
        validador.validarUnidades(unidades);
        return ajustar(id, unidades, "AGREGAR_STOCK");
    }

    @Override
    public ResultadoInventario quitarUnidades(int id, int unidades) {
        autorizador.exigir(Permiso.MODIFICAR);
        validador.validarUnidades(unidades);
        return ajustar(id, -unidades, "QUITAR_STOCK");
    }

    @Override
    public ResultadoInventario reabastecer(int id) {
        autorizador.exigir(Permiso.MODIFICAR);
        return ajustar(id, politica.unidadesAPedir(), "REABASTECER");
    }

    /**
     * Mismo orden que los demás comandos: escribe en la fuente de verdad,
     * proyecta a la base de lectura y deja constancia en la bitácora.
     */
    private ResultadoInventario ajustar(int id, int cambio, String accion) {
        Optional<Producto> ajustado;
        try {
            ajustado = repositorio.ajustarCantidad(id, cambio, sesion.nombreUsuario());
        } catch (AjusteInventarioInvalidoException e) {
            throw new ValidacionException(cambio < 0
                    ? "No hay suficientes unidades: solo quedan " + e.getDisponible() + "."
                    : "La existencia superaría el máximo permitido.");
        }
        if (!ajustado.isPresent()) {
            throw new ValidacionException("El producto ya no existe.");
        }
        Producto producto = ajustado.get();
        proyectar(() -> proyeccion.guardar(producto), accion + " id=" + id);
        bitacora.registrar(sesion.nombreUsuario(), accion, "Producto " + producto.getCodigo()
                + " cambio=" + cambio + " existencia=" + producto.getCantidad());
        return new ResultadoInventario(producto, cambio);
    }

    private void proyectar(Runnable actualizacion, String descripcion) {
        try {
            actualizacion.run();
        } catch (DatosException e) {
            LOG.log(Level.WARNING, "La base de lectura no se actualizó tras " + descripcion
                    + "; se corregirá en la próxima sincronización", e);
        }
    }
}
