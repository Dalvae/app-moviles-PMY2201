import java.util.Objects

data class Cliente(
    val nombre: String,
    val correo: String,
    val telefono: String,
) {
    // mismo nombre y correo = mismo cliente, el telefono puede cambiar
    override fun equals(other: Any?): Boolean {
        if (other is Cliente) {
            return nombre.equals(other.nombre, ignoreCase = true) && correo.equals(other.correo, ignoreCase = true)
        }
        return false
    }

    override fun hashCode(): Int = Objects.hash(nombre.lowercase(), correo.lowercase())

    override fun toString(): String = "$nombre <$correo> $telefono"
}

class RegistroClientes {
    private val clientes = mutableSetOf<Cliente>()

    val cantidad: Int get() = clientes.size
    val todos: List<Cliente> get() = clientes.toList()

    var duplicadosRechazados = 0
        private set

    // si ya existia (mismo nombre y correo) devuelve el que estaba, no lo guarda dos veces
    fun registrar(cliente: Cliente): Cliente {
        val yaEstaba = clientes.find { it == cliente }
        if (yaEstaba != null) {
            duplicadosRechazados++
            println("  $cliente ya estaba registrado como $yaEstaba, no se duplica")
            return yaEstaba
        }
        clientes.add(cliente)
        println("  Cliente registrado: $cliente")
        return cliente
    }

    fun listar() {
        clientes.forEach { println("  - $it") }
    }
}
