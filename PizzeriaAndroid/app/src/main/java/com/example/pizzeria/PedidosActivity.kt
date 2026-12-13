package com.example.pizzeria

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.PizzeriaCompartida
import com.example.pizzeria.ui.PantallaNuevoPedido
import com.example.pizzeria.ui.PantallaPedidos
import com.example.pizzeria.ui.TransicionPantalla
import com.example.pizzeria.ui.theme.PizzeriaTheme
import com.example.pizzeria.utilidades.pesos

class PedidosActivity : ComponentActivity() {

    private val pizzeriaViewModel: PizzeriaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // si llega por el enlace y no hay sesion, primero hay que ingresar
        if (!PizzeriaCompartida.pizzeria.haySesion()) {
            Toast.makeText(this, "Primero ingresa con tu usuario", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        pizzeriaViewModel.cargarProductos()
        val abrirFormulario = intent.getBooleanExtra(EXTRA_FORMULARIO, false)
        // pizzeria://pedido/3 -> 3
        val idEnlace = intent.data?.lastPathSegment?.toIntOrNull()

        setContent {
            PizzeriaTheme {
                val estado by pizzeriaViewModel.estado.observeAsState(EstadoPizzeria())
                var enFormulario by rememberSaveable { mutableStateOf(abrirFormulario) }
                val volverALista = { if (estado.guardando == null) enFormulario = false }
                BackHandler(enabled = enFormulario) { volverALista() }

                val aviso = idEnlace?.let { id ->
                    val pedido = estado.pedidos.find { it.id == id }
                    if (pedido != null) "Abriste el enlace del pedido #$id: ${pedido.estado.texto}" else "El pedido #$id no existe"
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    TransicionPantalla(visible = !enFormulario) {
                        PantallaPedidos(
                            pedidos = estado.pedidos,
                            guardando = estado.guardando,
                            avisoEnlace = aviso,
                            alNuevoPedido = { enFormulario = true },
                            alDespachar = { pedido ->
                                pizzeriaViewModel.cambiarEstado(pedido.id, EstadoPedido.EN_CAMINO) { iniciarSeguimiento(it) }
                            },
                            alCancelar = { pedido -> pizzeriaViewModel.cambiarEstado(pedido.id, EstadoPedido.CANCELADO) },
                            alCompartir = ::compartir,
                            alExportar = ::exportar,
                            alVolver = ::finish
                        )
                    }
                    TransicionPantalla(visible = enFormulario && estado.clientes.isNotEmpty()) {
                        PantallaNuevoPedido(
                            clientes = estado.clientes,
                            menu = estado.productos,
                            cargandoMenu = estado.cargandoProductos,
                            guardando = estado.guardando,
                            alGuardar = { cliente, productos, direccion ->
                                pizzeriaViewModel.agregarPedido(cliente, productos, direccion) { enFormulario = false }
                            },
                            alVolver = volverALista
                        )
                    }
                }
            }
        }
    }

    private fun iniciarSeguimiento(pedido: Pedido) {
        val intent = Intent(this, SeguimientoPedidoService::class.java)
        intent.putExtra(SeguimientoPedidoService.EXTRA_PEDIDO, pedido.id)
        ContextCompat.startForegroundService(this, intent)
    }

    // intent implicito: el usuario elige con que app mandarlo (correo, whatsapp, mensajes...)
    private fun compartir(pedido: Pedido) {
        val lineas = listOf(
            "Pedido #${pedido.id} de la Pizzeria",
            "Cliente: ${pedido.cliente.nombre}",
            "Direccion: ${pedido.direccion}"
        ) + pedido.cantidades().map { "- ${it.value} x ${it.key.nombre}" } + listOf(
            "Total: ${pesos(pedido.total)}",
            "Estado: ${pedido.estado.texto}",
            "Ver pedido: pizzeria://pedido/${pedido.id}"
        )
        val texto = lineas.joinToString("\n")

        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Pedido #${pedido.id}")
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        startActivity(Intent.createChooser(enviar, "Compartir pedido"))
    }

    // lee los pedidos por el content provider, igual que lo haria otra app, y los manda como texto separado por ;
    private fun exportar() {
        val cursor = contentResolver.query(PedidosProvider.CONTENT_URI, null, null, null, null) ?: return
        val lineas = mutableListOf(cursor.columnNames.joinToString(";"))
        cursor.use {
            while (it.moveToNext()) {
                lineas.add((0 until it.columnCount).joinToString(";") { i -> it.getString(i) })
            }
        }
        Toast.makeText(this, "${lineas.size - 1} pedidos leidos desde el content provider", Toast.LENGTH_SHORT).show()

        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Pedidos de la pizzeria")
            putExtra(Intent.EXTRA_TEXT, lineas.joinToString("\n"))
        }
        startActivity(Intent.createChooser(enviar, "Exportar pedidos"))
    }

    companion object {
        const val EXTRA_FORMULARIO = "com.example.pizzeria.extra.FORMULARIO"
    }
}
