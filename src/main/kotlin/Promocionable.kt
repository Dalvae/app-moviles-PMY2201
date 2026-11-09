import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KProperty

@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class Promocionable(val descuento: Int)

// saco equals/hashCode/toString porque los tienen todas
fun describirClase(clase: KClass<*>) {
    println("Clase ${clase.simpleName}")
    println("  propiedades:")
    val propiedades = clase.members.filterIsInstance<KProperty<*>>()
    propiedades.forEach { println("    - ${it.name}: ${it.returnType}") }

    println("  metodos:")
    val comunes = setOf("equals", "hashCode", "toString")
    val metodos = clase.members.filterIsInstance<KFunction<*>>().filter { it.name !in comunes }
    if (metodos.isEmpty()) println("    (solo equals, hashCode y toString)")
    metodos.forEach { println("    - ${it.name}()") }
}
