package Datos;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Configuración de las bases de datos (CQRS: una para escritura y otra para
 * lectura). Se lee de config/db.properties y se puede sobrescribir con
 * variables de entorno, así no quedan credenciales en el código.
 *
 * PATRÓN SINGLETON: la configuración se carga una sola vez y toda la
 * aplicación comparte la misma instancia. Se usa "double-checked locking"
 * con una variable volatile para que sea segura entre hilos y perezosa
 * (solo se carga cuando se pide). Solo la raíz de composición (CRUDMVC)
 * llama a getInstancia(); el resto la recibe inyectada.
 */
public final class ConfiguracionBD {

    private static final Path ARCHIVO = Paths.get("config", "db.properties");

    private static volatile ConfiguracionBD instancia;

    private final DatosConexion escritura;
    private final DatosConexion lectura;
    private final DatosConexion proyeccion;

    private ConfiguracionBD(DatosConexion escritura, DatosConexion lectura) {
        this.escritura = escritura;
        this.lectura = lectura;
        // La proyección escribe en la base de lectura con el usuario de
        // escritura: el usuario de lectura solo tiene permiso SELECT.
        this.proyeccion = new DatosConexion(lectura.getUrl(), escritura.getUsuario(), escritura.getContrasena());
    }

    /**
     * Devuelve la única instancia. La primera llamada lee el archivo; si
     * falla, lanza IllegalStateException y la siguiente llamada lo reintenta.
     */
    public static ConfiguracionBD getInstancia() {
        ConfiguracionBD local = instancia;
        if (local == null) {
            synchronized (ConfiguracionBD.class) {
                local = instancia;
                if (local == null) {
                    local = cargar(ARCHIVO);
                    instancia = local;
                }
            }
        }
        return local;
    }

    /** Base de escritura (comandos): tienda_v2. */
    public DatosConexion getEscritura() {
        return escritura;
    }

    /** Base de lectura (consultas): tienda_v2_lectura, solo SELECT. */
    public DatosConexion getLectura() {
        return lectura;
    }

    /** Base de lectura con permisos de escritura, para actualizar la proyección. */
    public DatosConexion getProyeccion() {
        return proyeccion;
    }

    private static ConfiguracionBD cargar(Path archivo) {
        Properties propiedades = new Properties();
        if (Files.exists(archivo)) {
            try (InputStream entrada = Files.newInputStream(archivo)) {
                propiedades.load(entrada);
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer el archivo " + archivo, e);
            }
        }
        return new ConfiguracionBD(
                leerConexion(propiedades, "escritura", "TIENDA_DB_ESCRITURA"),
                leerConexion(propiedades, "lectura", "TIENDA_DB_LECTURA"));
    }

    private static DatosConexion leerConexion(Properties propiedades, String prefijo, String prefijoEntorno) {
        String url = valor(prefijoEntorno + "_URL", propiedades.getProperty(prefijo + ".url"));
        String usuario = valor(prefijoEntorno + "_USUARIO", propiedades.getProperty(prefijo + ".usuario"));
        String contrasena = valor(prefijoEntorno + "_CONTRASENA", propiedades.getProperty(prefijo + ".contrasena"));

        if (vacio(url) || vacio(usuario) || contrasena == null) {
            throw new IllegalStateException("Falta la configuración de la base de " + prefijo + ".\n"
                    + "Copie config/db.properties.example como config/db.properties y complete los datos.");
        }
        return new DatosConexion(url.trim(), usuario.trim(), contrasena);
    }

    private static String valor(String variableEntorno, String valorArchivo) {
        String deEntorno = System.getenv(variableEntorno);
        return vacio(deEntorno) ? valorArchivo : deEntorno;
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "ConfiguracionBD{escritura=" + escritura + ", lectura=" + lectura + "}";
    }
}
