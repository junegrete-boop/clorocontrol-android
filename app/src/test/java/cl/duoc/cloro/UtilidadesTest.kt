package cl.duoc.cloro

import cl.duoc.cloro.data.DatosDemo
import cl.duoc.cloro.data.Rol
import cl.duoc.cloro.data.rolDesdeTexto
import cl.duoc.cloro.util.*
import org.junit.Assert.*
import org.junit.Test

class UtilidadesTest {

    @Test
    fun `fmtPpm usa dos decimales y coma`() {
        assertEquals("3,50 ppm", fmtPpm(3.5))
    }

    @Test
    fun `hace describe el tiempo transcurrido`() {
        val ahora = System.currentTimeMillis()
        assertEquals("ahora", hace(ahora))
        assertEquals("hace 5 min", hace(ahora - 5 * 60_000L))
        assertEquals("hace 2 h", hace(ahora - 2 * 3_600_000L))
        assertEquals("hace 3 d", hace(ahora - 3 * 86_400_000L))
    }

    @Test
    fun `nombreDesviacion distingue falta y exceso`() {
        assertEquals("Cloro insuficiente", nombreDesviacion("INSUFICIENTE"))
        assertEquals("Cloro excesivo", nombreDesviacion("EXCESIVO"))
    }

    @Test
    fun `rolDesdeTexto reconoce los 4 roles y usa OPERARIO por defecto`() {
        Rol.entries.forEach { assertEquals(it, rolDesdeTexto(it.name.lowercase())) }
        assertEquals(4, Rol.entries.size)
        assertEquals(Rol.OPERARIO, rolDesdeTexto("desconocido"))
    }

    @Test
    fun `buscarUsuario ignora mayusculas y espacios`() {
        assertEquals(Rol.ADMINISTRADOR, DatosDemo.buscarUsuario("  ADMIN@demo.cl ")?.rol)
        assertNull(DatosDemo.buscarUsuario("nadie@demo.cl"))
    }
}