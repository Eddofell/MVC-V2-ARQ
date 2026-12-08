package Servicio;

import Datos.RepositorioConsultasProducto;
import Modelo.Permiso;
import Modelo.Producto;
import Seguridad.Autorizador;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Consultas de productos sobre la base de lectura.
 */
public class ServicioConsultasProductoImpl implements ServicioConsultasProducto {

    private final RepositorioConsultasProducto repositorio;
    private final ValidadorProducto validador;
    private final Autorizador autorizador;

    public ServicioConsultasProductoImpl(RepositorioConsultasProducto repositorio, ValidadorProducto validador,
            Autorizador autorizador) {
        this.repositorio = Objects.requireNonNull(repositorio);
        this.validador = Objects.requireNonNull(validador);
        this.autorizador = Objects.requireNonNull(autorizador);
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) {
        autorizador.exigir(Permiso.CONSULTAR);
        validador.validarCodigo(codigo);
        return repositorio.buscarPorCodigo(codigo.trim());
    }

    @Override
    public List<Producto> listarCatalogo() {
        autorizador.exigir(Permiso.CONSULTAR);
        return repositorio.listarTodos();
    }
}
