# Pizzeria (PMY2201)

App de la pizzeria para Desarrollo App Moviles I.

## Consola (semanas 1 a 3)

Se corre con

```
./gradlew run
```

o abriendo la carpeta en IntelliJ y ejecutando `Main.kt`.

Para probar rapido: opcion 8 carga datos de prueba, 3 combina dos pedidos y 7 muestra el resumen del dia.

## Android (semana 5)

Esta en la carpeta `PizzeriaAndroid`, se abre con Android Studio y se corre en un emulador con Run.

Tiene 4 modulos: `app` (MainActivity y ViewModel), `datos` (Cliente, Producto, Pedido), `ui` (pantallas en Compose) y `utilidades` (validaciones y errores).

## Android (semana 6)

Se agregaron login, animaciones, menu y avisos de carga, todo con Jetpack Compose.

Usuario de prueba: `admin` / `pizza123`.

- Fade in al abrir la app y fade in / fade out al cambiar de pantalla, con `AnimatedVisibility` (400 ms de entrada, 250 ms de salida). La pantalla nueva espera a que la anterior termine de desaparecer.
- Menu desplegable (`DropdownMenu`) en la barra de arriba, con iconos: nuevo cliente, nuevo pedido, productos, actualizar resumen y cerrar sesion. Las opciones que no se pueden usar quedan desactivadas.
- `CircularProgressIndicator` y `LinearProgressIndicator` con mensaje: "Validando credenciales...", "Cargando clientes...", "Cargando pedidos...", "Generando resumen...", "Cargando productos...", "Guardando cliente..." y "Enviando pedido...".
- Pantalla de productos con el menu y sus promociones.

Como todavia no hay backend, `ServidorPizzeria` (modulo `datos`) hace de servidor. Ya tiene clientes y pedidos guardados. Al ingresar devuelve un token tipo JWT y todas las demas consultas lo piden; al cerrar sesion el token deja de servir. Cada respuesta se demora 300 ms mas 100 ms por registro que manda, asi que traer los pedidos o calcular el resumen se demora mas mientras mas productos se han vendido. El menu se trae una vez y despues sale de memoria sin esperar. Los datos se validan antes de mandarlos, asi los errores salen al tiro.

Todo el estado de la app esta en `EstadoPizzeria`, que el `PizzeriaViewModel` publica con LiveData.

### Pruebas

Probado en emulador Pixel 8 (API 36) y en un telefono Nothing A059 (Android 16) conectado por USB:

| Prueba | Resultado |
|---|---|
| Abrir la app | el login aparece con fade in |
| Ingresar con campos vacios | "Completa usuario y clave" sin ir al servidor |
| Clave incorrecta | "Validando credenciales..." y despues "Usuario o clave incorrectos" |
| Clave correcta | fade out del login, se cargan clientes y pedidos con barra de progreso y despues se genera el resumen |
| Teclado abierto | el boton queda visible arriba del teclado |
| Menu, cada opcion | navega a la pantalla que corresponde con fade out / fade in |
| Ver productos dos veces | la primera muestra "Cargando productos...", la segunda sale de memoria |
| Pedido sin productos | "El pedido no tiene productos" |
| Guardar pedido | boton desactivado y "Enviando pedido...", vuelve al inicio y el resumen se recalcula |
| Correo sin @ | "El correo no tiene formato nombre@dominio.com" |
| Guardar cliente | "Guardando cliente...", aparece en la lista y como ultimo cliente del resumen |
| Cerrar sesion | vuelve al login con fade y se borran los datos de la pantalla |

Ajuste despues de probar: con el teclado abierto el boton Ingresar quedaba tapado, se agrego `imePadding()` al login y al formulario de cliente. Tambien se bloqueo volver atras mientras se guarda un cliente o pedido, porque si se cerraba sesion en ese momento la app se caia.

En el telefono el teclado ponia mayuscula y autocorregia el usuario y el correo, asi que se agrego `KeyboardOptions` a esos campos para desactivarlo, y el campo de la clave usa el teclado de claves.

## Android (semana 8)

La app quedo dividida en tres activities y se agregaron un servicio, un content provider y un broadcast receiver.

- `MainActivity`: login, inicio con el logo, un resumen de la app y botones a Pedidos, Clientes y Repartidores. Pide el permiso de notificaciones.
- `PedidosActivity`: lista de pedidos (`LazyColumn`) con su estado y botones para despachar, cancelar y compartir. Tambien tiene el formulario de pedido, donde la direccion se valida mientras se escribe.
- `RepartidoresActivity`: repartidores con los pedidos que van llevando.
- `SeguimientoPedidoService`: servicio en primer plano. Al despachar un pedido avisa "en camino" y a los 12 segundos lo marca entregado y avisa de nuevo, aunque la app este cerrada.
- `PedidosProvider`: comparte los pedidos con otras apps en `content://com.example.pizzeria.pedidos/pedidos`. Es de solo lectura y pide el permiso `com.example.pizzeria.permiso.LEER_PEDIDOS`. El boton Exportar lee los pedidos por ahi.
- `RedWifiReceiver`: escucha los cambios de red; al conectarse a Wi-Fi avisa y vuelve a traer los pedidos.
- Intents: explicitos para abrir las activities y el servicio, implicito para compartir un pedido o exportarlos, y un intent filter para abrir un pedido desde el enlace `pizzeria://pedido/<numero>`.

Las tres activities usan la misma `Pizzeria` (`PizzeriaCompartida`), asi el servicio y el provider ven los mismos pedidos.

### Pruebas

Probado en emulador Pixel 8 (API 36):

| Prueba | Resultado |
|---|---|
| Abrir la app la primera vez | pide permiso para notificaciones |
| Boton Pedidos / Repartidores | abre la activity con intent explicito |
| Direccion "Los Leones" | "Falta el numero de la casa o depto" mientras se escribe |
| Guardar pedido con direccion y productos | aparece arriba de la lista con su numero |
| Compartir | se abre el selector de apps con los datos del pedido |
| Cancelar | el pedido queda "Cancelado" y no cuenta en el total vendido |
| Despachar y salir de la app | notificacion "Pedido #5 en camino" y a los 12 s "Pedido #5 entregado" |
| Repartidores con un pedido en camino | "Llevando #4 a ...", y queda disponible cuando se entrega |
| Exportar | se leen los pedidos desde el content provider y se pueden mandar como texto |
| `adb shell content query --uri content://com.example.pizzeria.pedidos/pedidos` | Permission Denial, pide `LEER_PEDIDOS` |
| `adb shell am start -a android.intent.action.VIEW -d pizzeria://pedido/5` | abre Pedidos con "Abriste el enlace del pedido #5" |
| Apagar y prender el Wi-Fi | "Sin Wi-Fi..." y despues "Conectado a Wi-Fi: sincronizando pedidos" |
| Girar el telefono | las pantallas se centran y se pueden recorrer |

Ajuste despues de probar: el aviso del servicio tardaba 10 segundos en salir (Android lo atrasa a proposito), se agrego `FOREGROUND_SERVICE_IMMEDIATE`. En el formulario de pedido el teclado tapaba el boton Guardar, se agrego `imePadding()`.

## Android (semana 9, EFT)

App final de la pizzeria. Repositorio: https://github.com/Dalvae/app-moviles-PMY2201

### Como correrla

1. Abrir la carpeta `PizzeriaAndroid` en Android Studio (JDK 21, SDK 37) y esperar el Gradle sync.
2. Elegir un emulador de celular (yo use Pixel 8, API 36) y darle Run a `app`.
3. O instalar el APK que viene en el zip: `adb install Pizzeria.apk`.
4. Al abrir, aceptar el permiso de notificaciones y entrar con uno de los usuarios de abajo.

Desde la terminal: `./gradlew assembleDebug` deja el APK en `app/build/outputs/apk/debug/` y `./gradlew test` corre las pruebas. Los datos viven en memoria mientras la app esta abierta (en el curso no vimos persistencia).

Usuarios de prueba:

| Usuario | Clave | Rol |
|---|---|---|
| `admin` | `pizza123` | administrador |
| `cajero` | `caja123` | personal |
| `vale` | `vale123` | cliente (Valentina Rojas) |
| `benja` | `benja123` | cliente (Benjamin Soto) |

Lo que hace:

- Login con usuario y clave, y una pantalla aparte para recuperar la clave: llega un codigo de 6 numeros como notificacion (en una app real llegaria al correo). Las claves no se guardan en texto, se guarda el hash (SHA-256). No lo pedian, lo agregue porque la pauta dice autenticacion segura. A los 3 intentos malos la cuenta se bloquea 30 s.
- Clientes y pedidos se pueden crear, editar, eliminar, buscar y ordenar. Los pedidos tienen estados (en preparacion, en camino, entregado o cancelado), se filtran por estado y se les asigna un repartidor (solo o a mano). Los repartidores son fijos.
- Registro de actividades: cada cosa que pasa queda anotada con la hora y quien la hizo, y se actualiza solo. Ademas cada pedido tiene su historial y se pueden dejar notas.
- Notificaciones: el pedido va en camino, esta por llegar (a los 90 s) y llego (a los 2 minutos), las promociones cuando entra un cliente, un descuento al tercer pedido entregado y un recordatorio al personal si un pedido lleva mas de un minuto sin despachar.
- El cliente (`vale` o `benja`) ve otra pantalla, solo con sus pedidos, la hora en que le llega el actual, las promociones y sus avisos.

Todas las pantallas cambian con fade in / fade out. Cada pantalla principal tiene su ViewModel en `app/viewmodel`, el detalle esta mas abajo en Arquitectura.

### Arquitectura (MVVM)

```mermaid
flowchart LR
  subgraph ui["modulo ui (vista)"]
    P[Pantallas Compose<br/>Login, Inicio, Clientes,<br/>Pedidos, Actividades, MiCuenta]
  end
  subgraph app["modulo app"]
    A[MainActivity<br/>PedidosActivity<br/>RepartidoresActivity]
    VM[viewmodel/<br/>Sesion, Inicio, Clientes,<br/>Pedidos, Actividades, MiCuenta<br/>+ BaseViewModel]
    S[servicios/<br/>SeguimientoPedidoService<br/>PedidosProvider, RedWifiReceiver<br/>Avisos]
    APP[PizzeriaApp]
  end
  subgraph datos["modulo datos (modelo)"]
    R[Pizzeria<br/>repositorio]
    SV[ServidorPizzeria<br/>servidor simulado]
    M[Cliente, Pedido, Producto,<br/>Usuario, Actividad]
  end
  U[modulo utilidades<br/>validaciones, errores, hash]
  A --> P
  P -- eventos --> VM
  VM -- LiveData --> P
  VM --> R
  S --> R
  APP -- escucha avisos --> R
  APP --> S
  R --> SV
  R --> M
  R --> U
  VM --> U
```

- **Modelo** (`datos`): `ServidorPizzeria` guarda todo en listas y mapas y pide el token en cada consulta; `Pizzeria` es el repositorio: valida, llama al servidor, anota cada accion en el registro y publica los datos con `StateFlow`.
- **ViewModel** (`app/viewmodel`): uno por pantalla principal. Cada uno lee los `StateFlow` del repositorio como `LiveData` y tiene las acciones de esa pantalla. `BaseViewModel` tiene lo comun: mensaje de carga, Snackbar y manejo de errores.
- **Vista** (`ui`): las pantallas reciben los datos y avisan cuando se toca algo, no calculan nada.

El repositorio publica los pedidos en vivo:

```kotlin
// datos/Pizzeria.kt
private val _pedidos = MutableStateFlow(listOf<Pedido>())
val pedidosEnVivo: StateFlow<List<Pedido>> = _pedidos

suspend fun agregarPedido(pedido: Pedido) {
    val guardado = servidor.guardarPedido(token, pedido)
    _pedidos.value = _pedidos.value + guardado
    registrar(TipoActividad.PEDIDO, "Nuevo pedido #${guardado.id} de ${guardado.cliente.nombre}: ...", guardado.id, guardado.cliente.id)
}
```

El ViewModel de la pantalla lo expone como LiveData y valida antes de mandar:

```kotlin
// app/viewmodel/PedidosViewModel.kt
class PedidosViewModel : BaseViewModel() {
    val pedidos: LiveData<List<Pedido>> = pizzeria.pedidosEnVivo.asLiveData()

    fun guardarPedido(id: Int?, cliente: Cliente, productos: List<Producto>, ...): String? {
        var pedido: Pedido? = null
        val error = intentar { pedido = pizzeria.validarPedido(cliente, productos, direccion, tamano, entrega, notas) }
        val listo = pedido ?: return error   // el error vuelve al formulario
        ejecutar("Enviando pedido...", "Pedido registrado", alTerminar) { pizzeria.agregarPedido(listo) }
        return null
    }
}
```

Y la Activity solo observa y le pasa el estado a la pantalla:

```kotlin
// app/PedidosActivity.kt
private val pedidosViewModel: PedidosViewModel by viewModels()
...
val pedidos by pedidosViewModel.pedidos.observeAsState(emptyList())
PantallaPedidos(
    pedidos = pedidos,
    alAsignar = { pedido, repartidor -> pedidosViewModel.asignarRepartidor(pedido.id, repartidor) },
    ...
)
```

### Validaciones

Los formularios revisan que no falten datos y que tengan el formato correcto. El error sale debajo del campo mientras se escribe o al tocar guardar:

| Formulario | Que valida |
|---|---|
| Login | usuario y clave vacios; clave incorrecta (intentos que quedan) y cuenta bloqueada |
| Recuperar clave | usuario o correo vacio; codigo de 6 numeros; clave nueva de 6 caracteres con letras y numeros; que las dos claves coincidan |
| Cliente | nombre (solo letras, minimo 3), correo `nombre@dominio.com`, telefono de 9 numeros, direccion con calle y numero, correo repetido |
| Pedido | direccion con calle y numero, al menos una pizza, cantidades de 1 a 100, notas hasta 120 caracteres |

Las reglas estan en `utilidades/Validaciones.kt` (`errorNombre`, `errorCorreo`, `errorTelefono`, `errorDireccion`, `errorClave`) y las usan tanto los formularios como el repositorio.

Si algo falla del lado del servidor (por ejemplo eliminar un cliente que tiene pedidos en curso) sale un aviso abajo en la pantalla y queda en el registro como error. Si la sesion expira se vuelve al login, y si pasa algo inesperado se muestra un mensaje en vez de cerrarse la app.

### Pruebas

```
cd PizzeriaAndroid
./gradlew test
./gradlew assembleDebug
```

Hice pruebas unitarias de la logica (33), se corren con `./gradlew test`. No las vimos en el curso, las use para no romper lo anterior al agregar cosas.

Probado en emulador Pixel 8 (API 36):

| Prueba | Resultado |
|---|---|
| Clave mala | "Usuario o clave incorrectos, te quedan 2 intentos" |
| Ingresar con los campos vacios | "Escribe tu usuario" y "Escribe tu clave" debajo de cada campo |
| Cliente con telefono de 4 numeros y direccion sin numero | el error sale debajo de cada campo mientras se escribe |
| Cliente con el correo de Valentina | "Ya hay un cliente con ese correo" debajo del correo |
| Recuperar clave de `admin` | llega la notificacion con el codigo, se cambia la clave y el login dice "Clave actualizada" |
| Eliminar a Tomas con un pedido en preparacion | no lo elimina y queda el error "El cliente tiene pedidos en curso" |
| Editar preferencias de Tomas | se actualiza la tarjeta |
| Guardar pedido vacio | "El pedido no tiene productos" |
| Elegir a Valentina en el pedido | la direccion se llena con la de ella |
| Despachar | se asigna repartidor y llegan "en camino", "esta por llegar" y "entregado" |
| Tercer pedido entregado de Valentina | notificacion "Ya llevas 3 pedidos, el proximo tiene 15% de descuento" |
| Cancelar pedido | Snackbar "Pedido #3 cancelado" y queda en el historial |
| Pedido sin despachar por mas de 1 minuto | recordatorio para el personal |
| Entrar como `vale` | ve solo sus pedidos, las promociones y sus avisos |
| Despachar un pedido de Valentina y entrar como `vale` | ve el pedido en camino con la hora estimada y a los 2 minutos pasa solo a su historial |

Ajuste despues de probar: el Snackbar no salia porque el mensaje se borraba antes de mostrarlo. Tambien la entrega simulada fallaba si en ese momento habia entrado un cliente, porque usaba la sesion de la app; ahora el repartidor confirma la entrega por su lado. Y al editar un cliente la tarjeta no cambiaba: `Cliente` comparaba solo por correo, entonces Compose y el StateFlow lo veian igual; ahora el correo repetido se revisa aparte.
