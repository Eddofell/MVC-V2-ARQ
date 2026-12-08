package Modelo;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Roles de usuario y los permisos que concede cada uno.
 */
public enum Rol {
    ADMIN(EnumSet.allOf(Permiso.class)),
    EDITOR(EnumSet.of(Permiso.CONSULTAR, Permiso.REGISTRAR, Permiso.MODIFICAR)),
    LECTOR(EnumSet.of(Permiso.CONSULTAR));

    private final Set<Permiso> permisos;

    Rol(Set<Permiso> permisos) {
        this.permisos = Collections.unmodifiableSet(permisos);
    }

    public boolean tiene(Permiso permiso) {
        return permisos.contains(permiso);
    }
}
