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
