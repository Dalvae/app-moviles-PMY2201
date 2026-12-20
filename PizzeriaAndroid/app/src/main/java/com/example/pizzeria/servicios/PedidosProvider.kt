package com.example.pizzeria.servicios

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.core.net.toUri
import com.example.pizzeria.datos.PizzeriaCompartida

// comparte los pedidos con otras apps (solo lectura). Para leerlos piden el permiso LEER_PEDIDOS del manifest
class PedidosProvider : ContentProvider() {

    private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(AUTHORITY, "pedidos", TODOS)
        addURI(AUTHORITY, "pedidos/#", UNO)
    }

    override fun onCreate(): Boolean = true

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor {
        val guardados = PizzeriaCompartida.pizzeria.pedidosGuardados()
        val pedidos = when (uriMatcher.match(uri)) {
            TODOS -> guardados
            UNO -> guardados.filter { it.id == ContentUris.parseId(uri).toInt() }
            else -> throw IllegalArgumentException("URI desconocida: $uri")
        }
        val cursor = MatrixCursor(COLUMNAS)
        for (pedido in pedidos) {
            cursor.addRow(arrayOf(pedido.id, pedido.cliente.nombre, pedido.direccion, pedido.estado.texto, pedido.repartidor ?: "", pedido.total))
        }
        return cursor
    }

    override fun getType(uri: Uri): String = when (uriMatcher.match(uri)) {
        TODOS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.pedidos"
        UNO -> "vnd.android.cursor.item/vnd.$AUTHORITY.pedidos"
        else -> throw IllegalArgumentException("URI desconocida: $uri")
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri = throw UnsupportedOperationException("Los pedidos solo se pueden leer")

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Los pedidos solo se pueden leer")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Los pedidos solo se pueden leer")

    companion object {
        const val AUTHORITY = "com.example.pizzeria.pedidos"
        val CONTENT_URI: Uri = "content://$AUTHORITY/pedidos".toUri()
        val COLUMNAS = arrayOf("_id", "cliente", "direccion", "estado", "repartidor", "total")
        private const val TODOS = 1
        private const val UNO = 2
    }
}
