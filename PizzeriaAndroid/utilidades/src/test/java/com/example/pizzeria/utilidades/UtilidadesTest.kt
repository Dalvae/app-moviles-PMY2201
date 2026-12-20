package com.example.pizzeria.utilidades

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UtilidadesTest {

    @Test
    fun hashSiempreDaLoMismoYCambiaConLaSal() {
        assertEquals(hashClave("pizza123", "admin"), hashClave("pizza123", "admin"))
        assertNotEquals(hashClave("pizza123", "admin"), hashClave("pizza123", "cajero"))
        assertEquals(64, hashClave("x", "y").length)
    }

    @Test
    fun claveDebil() {
        assertEquals("La clave tiene que tener al menos 6 caracteres", errorClave("ab1"))
        assertEquals("La clave tiene que tener letras y numeros", errorClave("abcdefg"))
        assertNull(errorClave("pizza2026"))
    }

    @Test
    fun correoOculto() {
        assertEquals("v*********@gmail.com", ocultarCorreo("vale.rojas@gmail.com"))
    }

    @Test
    fun telefonos() {
        assertEquals("+56 (9) 5555-1234", formatearTelefono("955551234"))
        assertEquals("+56 (9) 5555-1234", formatearTelefono("+56 (9) 5555-1234"))
        assertEquals("+56 (22) 678-1234", formatearTelefono("226781234"))
        assertNull(formatearTelefono("1234"))
    }

    @Test
    fun direcciones() {
        assertEquals("Escribe la calle y el numero", errorDireccion("abc"))
        assertEquals("Falta el numero de la casa o depto", errorDireccion("Los Leones"))
        assertNull(errorDireccion("Los Leones 1240"))
    }

    @Test
    fun intentarDevuelveElMensaje() {
        assertEquals("malo", intentar { throw DatoInvalidoException("malo") })
        assertNull(intentar { })
    }

    @Test
    fun erroresPorCampo() {
        assertEquals("Falta el nombre", errorNombre("  "))
        assertEquals("El nombre solo puede tener letras", errorNombre("Ana 123"))
        assertNull(errorNombre("Ana Díaz"))
        assertEquals("Falta el correo", errorCorreo(""))
        assertEquals("El correo no tiene formato nombre@dominio.com", errorCorreo("ana@gmail"))
        assertEquals("El telefono tiene que tener 9 numeros", errorTelefono("1234"))
        assertNull(errorTelefono("9 8765 4321"))
    }
}
