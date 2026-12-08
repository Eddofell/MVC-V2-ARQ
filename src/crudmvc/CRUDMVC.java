package crudmvc;

import Controlador.ConvertidorProducto;
import Controlador.CtrlCatalogo;
import Controlador.CtrlLogin;
import Controlador.CtrlProducto;
import Datos.BitacoraMySQL;
import Datos.ConfiguracionBD;
import Datos.DatosException;
import Datos.FabricaConexiones;
import Datos.FabricaConexionesMySQL;
import Datos.ProyeccionProducto;
import Datos.ProyeccionProductoMySQL;
import Datos.RepositorioComandosProducto;
import Datos.RepositorioComandosProductoMySQL;
import Datos.RepositorioConsultasProductoMySQL;
import Datos.UsuarioRepositorioMySQL;
import Seguridad.Autenticador;
import Seguridad.AutenticadorBD;
import Seguridad.Autorizador;
import Seguridad.AutorizadorPorRol;
import Seguridad.Bitacora;
import Seguridad.HasherPbkdf2;
import Seguridad.SesionUsuario;
import Servicio.PoliticaInventario;
import Servicio.PoliticaInventarioAleatoria;
import Servicio.ServicioComandosProducto;
import Servicio.ServicioComandosProductoImpl;
import Servicio.ServicioConsultasProducto;
import Servicio.ServicioConsultasProductoImpl;
import Servicio.SincronizadorLectura;
import Servicio.ValidadorProducto;
import Vista.frmCatalogo;
import Vista.frmLogin;
import Vista.frmProducto;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Random;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Punto de entrada y raíz de composición: es el único lugar donde se crean
 * las implementaciones concretas y se inyectan en quien las necesita. También
 * es el único lugar que llama a getInstancia() de los Singleton.
 *
 * @author MRoblesDev
 */
public final class CRUDMVC {

    private static final Logger LOG = Logger.getLogger(CRUDMVC.class.getName());

    private CRUDMVC() {
    }

    public static void main(String[] args) {
        configurarRegistro();
        aplicarAspectoNimbus();

        // Singleton: única instancia de la configuración (se lee una sola vez).
        final ConfiguracionBD configuracion;
        try {
            configuracion = ConfiguracionBD.getInstancia();
        } catch (IllegalStateException e) {
            LOG.log(Level.SEVERE, "Configuración de base de datos inválida", e);
            JOptionPane.showMessageDialog(null, e.getMessage(), "Configuración", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // CQRS: una fábrica de conexiones por base.
        FabricaConexiones escritura = new FabricaConexionesMySQL(configuracion.getEscritura());
        FabricaConexiones lectura = new FabricaConexionesMySQL(configuracion.getLectura());
        FabricaConexiones proyeccionBD = new FabricaConexionesMySQL(configuracion.getProyeccion());

        // Singleton: única sesión de usuario, que se inyecta a quien la usa.
        SesionUsuario sesion = SesionUsuario.getInstancia();

        Bitacora bitacora = new BitacoraMySQL(escritura);
        Autorizador autorizador = new AutorizadorPorRol(sesion);
        Autenticador autenticador = new AutenticadorBD(
                new UsuarioRepositorioMySQL(escritura), new HasherPbkdf2(), bitacora);

        // Inventario: stock bajo con menos de 5 unidades; cada pedido trae
        // entre 10 y 20 unidades al azar.
        PoliticaInventario politica = new PoliticaInventarioAleatoria(new Random(), 5, 10, 20);

        ValidadorProducto validador = new ValidadorProducto();
        RepositorioComandosProducto repositorioComandos = new RepositorioComandosProductoMySQL(escritura);
        ProyeccionProducto proyeccion = new ProyeccionProductoMySQL(proyeccionBD);
        ServicioComandosProducto comandos = new ServicioComandosProductoImpl(
                repositorioComandos, proyeccion, validador, autorizador, bitacora, sesion, politica);
        ServicioConsultasProducto consultas = new ServicioConsultasProductoImpl(
                new RepositorioConsultasProductoMySQL(lectura), validador, autorizador);

        sincronizarLectura(new SincronizadorLectura(repositorioComandos, proyeccion));

        SwingUtilities.invokeLater(() -> {
            Runnable abrirProductos = () -> {
                frmProducto ventanaProductos = new frmProducto();
                CtrlCatalogo catalogo = new CtrlCatalogo(new frmCatalogo(ventanaProductos),
                        comandos, consultas, politica, autorizador);
                catalogo.iniciar();
                new CtrlProducto(ventanaProductos, comandos, consultas, new ConvertidorProducto(),
                        autorizador, sesion, catalogo::abrir).iniciar();
            };
            new CtrlLogin(new frmLogin(), autenticador, sesion, abrirProductos).iniciar();
        });
    }

    /**
     * Copia la base de escritura a la de lectura al arrancar. Si falla, la
     * aplicación sigue funcionando, pero las búsquedas pueden mostrar datos
     * desactualizados hasta la siguiente sincronización.
     */
    private static void sincronizarLectura(SincronizadorLectura sincronizador) {
        try {
            int cantidad = sincronizador.sincronizar();
            LOG.log(Level.INFO, "Base de lectura sincronizada: {0} productos", cantidad);
        } catch (DatosException e) {
            LOG.log(Level.WARNING, "No se pudo sincronizar la base de lectura", e);
        }
    }

    private static void configurarRegistro() {
        try {
            Files.createDirectories(Paths.get("logs"));
            FileHandler archivo = new FileHandler("logs/tienda-%g.log", 1000000, 5, true);
            archivo.setFormatter(new SimpleFormatter());
            Logger.getLogger("").addHandler(archivo);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudo crear el archivo de log", e);
        }
    }

    private static void aplicarAspectoNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            LOG.log(Level.FINE, "No se pudo aplicar Nimbus", e);
        }
    }
}
