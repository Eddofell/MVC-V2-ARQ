package Seguridad;

import Datos.DatosException;
import Datos.UsuarioRepositorio;
import Modelo.Usuario;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Autentica contra la tabla de usuarios. Bloquea temporalmente una cuenta
 * después de varios intentos fallidos y registra cada intento en la bitácora.
 */
public class AutenticadorBD implements Autenticador {

    private static final Logger LOG = Logger.getLogger(AutenticadorBD.class.getName());
    private static final int MAX_INTENTOS = 5;
    private static final long BLOQUEO_MS = 5 * 60 * 1000L;
    private static final String MENSAJE_INVALIDO = "Usuario o contraseña incorrectos.";

    private final UsuarioRepositorio usuarios;
    private final HasherContrasenas hasher;
    private final Bitacora bitacora;
    private final Map<String, IntentosFallidos> fallidos = new ConcurrentHashMap<>();
    // Se verifica contra este hash cuando el usuario no existe, para que la
    // respuesta tarde lo mismo y no revele qué usuarios existen.
    private final String hashFicticio;

    public AutenticadorBD(UsuarioRepositorio usuarios, HasherContrasenas hasher, Bitacora bitacora) {
        this.usuarios = Objects.requireNonNull(usuarios);
        this.hasher = Objects.requireNonNull(hasher);
        this.bitacora = Objects.requireNonNull(bitacora);
        this.hashFicticio = hasher.generarHash("contrasena-ficticia".toCharArray());
    }

    @Override
    public Usuario iniciarSesion(String nombreUsuario, char[] contrasena) {
        String clave = nombreUsuario == null ? "" : nombreUsuario.trim().toLowerCase(Locale.ROOT);
        if (clave.isEmpty() || contrasena == null || contrasena.length == 0) {
            throw new AutenticacionException("Escriba su usuario y su contraseña.");
        }
        if (estaBloqueado(clave)) {
            bitacora.registrar(clave, "LOGIN_BLOQUEADO", "Intento durante el bloqueo");
            throw new AutenticacionException("Demasiados intentos fallidos. Espere unos minutos e intente de nuevo.");
        }

        Optional<Usuario> encontrado;
        try {
            encontrado = usuarios.buscarPorNombre(clave);
        } catch (DatosException e) {
            LOG.log(Level.SEVERE, "Error al consultar usuarios", e);
            throw new AutenticacionException("No se pudo conectar con la base de datos.");
        }

        String hash = encontrado.isPresent() ? encontrado.get().getHashContrasena() : hashFicticio;
        boolean contrasenaValida = hasher.verificar(contrasena, hash);

        if (!encontrado.isPresent() || !contrasenaValida || !encontrado.get().isActivo()) {
            registrarFallo(clave);
            bitacora.registrar(clave, "LOGIN_FALLIDO", "Credenciales inválidas o cuenta inactiva");
            throw new AutenticacionException(MENSAJE_INVALIDO);
        }

        fallidos.remove(clave);
        Usuario usuario = encontrado.get();
        bitacora.registrar(usuario.getNombreUsuario(), "LOGIN", "Rol " + usuario.getRol());
        return usuario;
    }

    private boolean estaBloqueado(String clave) {
        IntentosFallidos intentos = fallidos.get(clave);
        if (intentos == null || intentos.cantidad < MAX_INTENTOS) {
            return false;
        }
        if (System.currentTimeMillis() - intentos.ultimo > BLOQUEO_MS) {
            fallidos.remove(clave);
            return false;
        }
        return true;
    }

    private void registrarFallo(String clave) {
        fallidos.compute(clave, (k, previo) -> {
            IntentosFallidos actual = previo == null ? new IntentosFallidos() : previo;
            actual.cantidad++;
            actual.ultimo = System.currentTimeMillis();
            return actual;
        });
    }

    private static final class IntentosFallidos {

        int cantidad;
        long ultimo;
    }
}
