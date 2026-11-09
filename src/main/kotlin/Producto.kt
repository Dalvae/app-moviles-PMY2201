import java.util.Objects
import kotlin.reflect.KProperty

enum class Categoria(val texto: String) {
    PIZZA("Pizza"),
    BEBIDA("Bebida"),
    INGREDIENTE("Ingrediente extra"),
}

open class Producto(
    val nombre: String,
    val precio: Int,
    val categoria: Categoria,
) {
    // que se descuenta del inventario por cada unidad vendida, cada subclase lo define
    open val consumo: Map<String, Int> = emptyMap()

    var descuento: Int = 0

    val enPromocion: Boolean get() = descuento > 0

    // el precio no importa, sigue siendo la misma pizza
    override fun equals(other: Any?): Boolean {
        if (other is Producto) {
            return nombre.equals(other.nombre, ignoreCase = true) && categoria == other.categoria
        }
        return false
    }

    override fun hashCode(): Int = Objects.hash(nombre.lowercase(), categoria)

    override fun toString(): String = "$nombre (${categoria.texto}) ${pesos(precio)}"
}

class Pizza(
    nombre: String,
    precio: Int,
    val ingredientes: Map<String, Int>,
) : Producto(nombre, precio, Categoria.PIZZA) {
    override val consumo: Map<String, Int> get() = ingredientes
}

class Bebida(
    nombre: String,
    precio: Int,
    val litros: Double,
) : Producto(nombre, precio, Categoria.BEBIDA) {
    override val consumo: Map<String, Int> get() = mapOf("bebida" to 1)
}

class IngredienteExtra(
    nombre: String,
    precio: Int,
    val ingrediente: String,
) : Producto(nombre, precio, Categoria.INGREDIENTE) {
    override val consumo: Map<String, Int> get() = mapOf(ingrediente to 1)
}

// los productos en promo llevan @Promocionable, el init les pone el descuento leyendo la anotacion
class Menu {
    @Promocionable(descuento = 20)
    val pepperoni = Pizza("Pepperoni", 8990, mapOf("masa" to 1, "salsa" to 1, "queso" to 2, "pepperoni" to 2))

    val cuatroQuesos = Pizza("Cuatro Quesos", 9990, mapOf("masa" to 1, "salsa" to 1, "queso" to 4))

    @Promocionable(descuento = 15)
    val napolitana = Pizza("Napolitana", 8490, mapOf("masa" to 1, "salsa" to 1, "queso" to 2, "tomate" to 2, "aceitunas" to 1))

    val vegetariana = Pizza("Vegetariana", 8790, mapOf("masa" to 1, "salsa" to 1, "queso" to 1, "tomate" to 1, "pimenton" to 2, "champinones" to 2))

    val bebida = Bebida("Bebida 1.5 L", 2490, 1.5)

    @Promocionable(descuento = 50)
    val quesoExtra = IngredienteExtra("Queso extra", 1500, "queso")

    val todo: List<Producto> = listOf(pepperoni, cuatroQuesos, napolitana, vegetariana, bebida, quesoExtra)

    init {
        for ((producto, descuento) in leerPromociones()) {
            producto.descuento = descuento
        }
    }

    fun leerPromociones(): Map<Producto, Int> {
        val promos = mutableMapOf<Producto, Int>()
        for (propiedad in this::class.members.filterIsInstance<KProperty<*>>()) {
            val anotacion = propiedad.annotations.filterIsInstance<Promocionable>().firstOrNull()
            if (anotacion != null) {
                val producto = propiedad.call(this)
                if (producto is Producto) promos[producto] = anotacion.descuento
            }
        }
        return promos
    }
}

// formato de pesos chilenos, ej: 8990 -> $8.990
fun pesos(monto: Int): String = "$" + "%,d".format(monto).replace(',', '.')
