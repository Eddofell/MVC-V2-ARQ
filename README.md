# CRUD MVC Java MySQL — Versión 2

Versión refactorizada del proyecto original (`CRUD-MVC-Java-MySQL-main`). Aplica las correcciones de las auditorías de **SRP, composición sobre herencia, diseño orientado a interfaces, DIP, inyección de dependencias y seguridad** (encriptación, autenticación, autorización y auditoría). Además agrega el **patrón Singleton** y el **principio CQRS**.

La versión original queda intacta en `../CRUD-MVC-Java-MySQL-main` y usa su propia base `tienda`, así que puedes comparar el antes y el ahora.

## Requisitos 📋
- JDK 8 o superior
- MySQL **8.0.16** o superior (para que se apliquen los `CHECK`)
- Connector/J 8.0 (incluido: `mysql-connector-java-8.0.28.jar`)

## Cómo ejecutarlo

1. Ejecuta `tienda_v2.sql` en MySQL con un usuario administrador, por ejemplo `root` desde MySQL Workbench. El script crea:
   - La base de **escritura** `tienda_v2`, con las tablas `producto`, `usuario` y `bitacora` y los usuarios de prueba.
   - La base de **lectura** `tienda_v2_lectura`, con la tabla `producto_lectura`.
   - Dos usuarios de MySQL con privilegios mínimos: `tienda_escritura` y `tienda_lectura`.
2. Revisa `config/db.properties`. Si cambias las contraseñas de los usuarios de MySQL en el SQL, cámbialas también aquí. Este archivo está en `.gitignore`; la plantilla es `config/db.properties.example`.
3. Abre el proyecto en NetBeans (aparece como **CRUDMVC-v2**) y ejecútalo. La carpeta de trabajo debe ser la raíz del proyecto, porque ahí se buscan `config/` y `logs/`.

### Usuarios de prueba (solo para desarrollo)

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `admin` | `Admin.2026!` | ADMIN | Consultar, registrar, modificar y eliminar |
| `editor` | `Editor.2026!` | EDITOR | Consultar, registrar y modificar |
| `lector` | `Lector.2026!` | LECTOR | Solo consultar |

> Cambia o elimina estos usuarios antes de usar el sistema con datos reales.

## Estructura

```
src/
├── crudmvc/      CRUDMVC → punto de entrada y raíz de composición (único lugar con "new" de implementaciones y con getInstancia())
├── Modelo/       Producto, Usuario, Rol, Permiso
├── Vista/        VistaProducto, VistaLogin, VistaCatalogo (interfaces), frmProducto, frmLogin,
│                 frmCatalogo, DialogoStockBajo, IconoAdvertencia, FormularioProducto, FilaCatalogo
├── Controlador/  CtrlProducto, CtrlLogin, CtrlCatalogo, ConvertidorProducto
├── Servicio/     ServicioComandosProducto, ServicioConsultasProducto, PoliticaInventario (interfaces)
│                 + implementaciones, ResultadoInventario, SincronizadorLectura, ValidadorProducto,
│                 ValidacionException
├── Seguridad/    Autenticador, Autorizador, HasherContrasenas, Bitacora (interfaces) + implementaciones,
│                 SesionUsuario (Singleton)
└── Datos/        RepositorioComandosProducto, RepositorioConsultasProducto, ProyeccionProducto,
                  UsuarioRepositorio, FabricaConexiones (interfaces) + implementaciones MySQL,
                  ConfiguracionBD (Singleton), DatosConexion
```

Las dependencias van en un solo sentido: **Vista ← Controlador → Servicio → (Datos, Seguridad)**. Cada capa conoce a la siguiente solo por su interfaz.

## Catálogo y alerta de stock bajo

El botón **Mostrar catálogo** de la pantalla de productos abre una tabla con todos los productos (código, nombre, precio y cantidad). Las filas con stock bajo se ven en rojo.

| Acción | Quién puede | Qué hace |
|---|---|---|
| Ver el catálogo | Todos los roles | Consulta la base de **lectura** (`listarCatalogo`) |
| **Vender / quitar** | ADMIN, EDITOR | Resta las unidades indicadas (simula una compra de un cliente). No deja la existencia en negativo |
| **Agregar** | ADMIN, EDITOR | Suma las unidades indicadas |
| **Pedir más inventario** | ADMIN, EDITOR | Suma entre **10 y 20 unidades al azar**. Se activa con un producto en stock bajo |

**Caso de uso «alerta de bajo inventario»:** si después de un movimiento quedan **menos de 5 unidades**, aparece una alerta (triángulo amarillo y el texto «Stock bajo de …» en rojo) con los botones *Pedir más inventario* y *Cerrar*.

| Pieza | Principio |
|---|---|
| `PoliticaInventario` (interfaz) + `PoliticaInventarioAleatoria` | Las reglas (mínimo 5, pedido de 10 a 20) están en un solo lugar (SRP) y el `Random` se inyecta, así que en las pruebas se usa una semilla fija (DI) |
| `agregarUnidades`, `quitarUnidades`, `reabastecer` en `ServicioComandosProducto` | Son **comandos** (CQRS): verifican el permiso `MODIFICAR`, escriben en `tienda_v2`, proyectan a la base de lectura y quedan en la bitácora (`AGREGAR_STOCK`, `QUITAR_STOCK`, `REABASTECER`) |
| `ResultadoInventario` | El comando devuelve solo su propio resultado. La alerta se decide con ese dato y no con la base de lectura, que puede ir un poco atrasada (consistencia eventual) |
| `RepositorioComandosProductoMySQL.ajustarCantidad` | Usa una transacción con `SELECT … FOR UPDATE`. Dos ventas al mismo tiempo no se pisan ni dejan la existencia en negativo |
| `VistaCatalogo` (interfaz) + `frmCatalogo` | El controlador no conoce Swing. `FilaCatalogo` ya llega marcada como stock bajo, así que la vista no conoce la regla |

## Patrón Singleton

| Clase | Por qué solo debe haber una | Implementación |
|---|---|---|
| `Datos.ConfiguracionBD` | La configuración se lee **una sola vez** de `config/db.properties` y la comparte toda la aplicación | Constructor `private`, `getInstancia()` perezoso con *double-checked locking* y una variable `volatile` (seguro entre hilos). Si la carga falla, la siguiente llamada la reintenta |
| `Seguridad.SesionUsuario` | En una aplicación de escritorio hay **una sola sesión** de usuario | Constructor `private` e idioma *Initialization-on-demand holder*: la JVM crea la instancia de forma perezosa y segura entre hilos, sin `synchronized` |

**Singleton sin perder DIP ni inyección de dependencias:** solo `CRUDMVC.main` llama a `getInstancia()`. Las demás clases reciben la instancia por constructor y no saben que es un Singleton. Así se evita el antipatrón de llamar a `getInstancia()` desde cualquier parte, que oculta dependencias y dificulta las pruebas.

## Principio CQRS (Command Query Responsibility Segregation)

```
                     ┌──────────────────────────┐
   Guardar ─────────►│ ServicioComandosProducto │──► RepositorioComandosProducto ──► BD ESCRITURA (tienda_v2)
   Modificar         │ autoriza · valida ·      │                                         │ fuente de verdad
   Eliminar          │ escribe · proyecta ·     │──► ProyeccionProducto ──────┐           │
                     │ bitácora                 │                             ▼           │
                     └──────────────────────────┘                  BD LECTURA (tienda_v2_lectura)
                     ┌──────────────────────────┐                             ▲
   Buscar ──────────►│ ServicioConsultasProducto│──► RepositorioConsultasProducto (usuario solo SELECT)
                     └──────────────────────────┘
   Al arrancar: SincronizadorLectura copia toda la BD de escritura a la de lectura.
```

| Parte | Detalle |
|---|---|
| **Comandos** (cambian datos) | `registrar`, `modificar` y `eliminar` en `ServicioComandosProducto`. Escriben en `tienda_v2` con el usuario `tienda_escritura` |
| **Consultas** (solo leen) | `buscarPorCodigo` en `ServicioConsultasProducto`. Lee de `tienda_v2_lectura` con el usuario `tienda_lectura`, que **solo tiene `SELECT`** |
| **Sincronización** | Después de cada comando, `ProyeccionProducto` actualiza la base de lectura. Si esa actualización falla, el comando **no se pierde**, porque ya está en la fuente de verdad: queda en el log y se corrige al reiniciar la aplicación con `SincronizadorLectura` (consistencia eventual) |
| **Modelo de lectura** | `producto_lectura` solo tiene los datos que se muestran, sin campos de auditoría, e indexa `codigo` para las búsquedas |

## Antes y ahora

| Principio | Antes (v1) | Ahora (v2) |
|---|---|---|
| **SRP** | `CtrlProducto` leía y convertía campos, mostraba `JOptionPane`, configuraba la ventana y limpiaba el formulario. `Conexion` mezclaba la configuración con la conexión | Cada responsabilidad tiene su clase: la vista muestra, `ConvertidorProducto` convierte, `ValidadorProducto` valida, los servicios orquestan, los repositorios persisten y `ConfiguracionBD` configura |
| **Composición vs. herencia** | `ConsultasProducto extends Conexion` | Los repositorios **reciben** una `FabricaConexiones`. La única herencia que queda es la de Swing (`JFrame`) y la de las excepciones |
| **Orientación a interfaces** | Solo `ActionListener` | 15 interfaces propias: `VistaProducto`, `VistaLogin`, `VistaCatalogo`, `ServicioComandosProducto`, `ServicioConsultasProducto`, `PoliticaInventario`, `RepositorioComandosProducto`, `RepositorioConsultasProducto`, `ProyeccionProducto`, `UsuarioRepositorio`, `FabricaConexiones`, `Autenticador`, `Autorizador`, `HasherContrasenas` y `Bitacora` |
| **DIP** | El controlador dependía de `frmProducto` y `ConsultasProducto` (clases concretas) | El controlador depende de `VistaProducto` y de los servicios de comandos y consultas, y estos dependen de interfaces de repositorio, `Autorizador` y `Bitacora` |
| **Inyección de dependencias** | Solo el constructor de `CtrlProducto`. La capa de datos creaba sus propias dependencias | Todas las clases reciben sus dependencias por constructor (con `final` y `requireNonNull`), y `CRUDMVC.main` las conecta |
| **Singleton** | No existía | `ConfiguracionBD` y `SesionUsuario` |
| **CQRS** | Una clase con todo el CRUD y una sola base | Comandos y consultas separados, con una base de escritura y otra de lectura sincronizadas |
| **Vista** | Componentes `public` y un `main()` propio que abría la ventana sin controlador | Componentes `private`, sin `main()`, y eventos expuestos con `alGuardar(Runnable)`, etc. |
| **Credenciales de BD** | `root` / `password` escritas en el código | `config/db.properties` (fuera de Git) o variables de entorno, con los usuarios `tienda_escritura` y `tienda_lectura` de privilegios mínimos |
| **Encriptación** | Ninguna | TLS (`sslMode=REQUIRED` y `REQUIRE SSL` en los usuarios) y contraseñas con hash PBKDF2-HMAC-SHA256, sal aleatoria y 210 000 iteraciones |
| **Autenticación** | No existía | Pantalla de login, mensaje genérico ante error, bloqueo de 5 minutos tras 5 intentos fallidos, tiempo constante aunque el usuario no exista y borrado de la contraseña de memoria |
| **Autorización** | No existía | Roles ADMIN, EDITOR y LECTOR. Se verifica en los **servicios** (no solo deshabilitando botones) |
| **Auditoría** | Solo `System.err.println` | Tabla `bitacora` (login, fallos, bloqueos y comandos), campos `creado_por` y `modificado_por` y logs rotativos en `logs/` |
| **Catálogo e inventario** | No existía | Tabla con todos los productos, ventas y entradas de unidades, alerta de stock bajo (menos de 5) y pedido aleatorio de 10 a 20 unidades |
| **Validación y errores** | `NumberFormatException` sin control y conexiones sin cerrar | Mensajes claros, `try-with-resources`, confirmación antes de eliminar, `UNIQUE(codigo)` y `CHECK` en la BD |

## Pendiente (fuera del alcance de esta versión)
- Actualizar el driver a `mysql-connector-j` reciente.
- Usar `sslMode=VERIFY_IDENTITY` con un certificado del servidor en producción.
- Cifrar en reposo la base de datos y los respaldos.
- Firmar el JAR.
- Agregar pruebas automatizadas (JUnit) dentro del proyecto.
- CQRS: para varias instancias o servidores, cambiar la proyección síncrona por eventos o una tabla *outbox*, o por replicación de MySQL.

## Autores ✒️
- **Marco Robles** — proyecto original — [mroblesdev](https://github.com/mroblesdev)

## Licencia 📄
MIT. Consulta [LICENSE](LICENSE).
