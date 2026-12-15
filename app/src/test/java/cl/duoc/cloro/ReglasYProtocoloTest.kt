package cl.duoc.cloro

import cl.duoc.cloro.util.*
import org.junit.Assert.*
import org.junit.Test

class ReglasYProtocoloTest {

    @Test
    fun `clasificar y tipoDesviacion evaluan todos los rangos`() {
        assertEquals(Reglas.Estado.CRITICO, Reglas.clasificar(1.5))
        assertEquals("INSUFICIENTE", Reglas.tipoDesviacion(1.5))

        assertEquals(Reglas.Estado.ADVERTENCIA, Reglas.clasificar(2.5))
        assertEquals("INSUFICIENTE", Reglas.tipoDesviacion(2.5))

        assertEquals(Reglas.Estado.NORMAL, Reglas.clasificar(4.0))
        assertEquals("NINGUNA", Reglas.tipoDesviacion(4.0))

        assertEquals(Reglas.Estado.ADVERTENCIA, Reglas.clasificar(5.5))
        assertEquals("EXCESIVO", Reglas.tipoDesviacion(5.5))

        assertEquals(Reglas.Estado.CRITICO, Reglas.clasificar(6.8))
        assertEquals("EXCESIVO", Reglas.tipoDesviacion(6.8))
    }

    @Test
    fun `validaciones de formularios retornan error o null correctamente`() {
        assertNotNull(Reglas.validarCorreo(""))
        assertNotNull(Reglas.validarCorreo("correo-invalido"))
        assertNull(Reglas.validarCorreo("admin@demo.cl"))

        assertNotNull(Reglas.validarClave("123"))
        assertNull(Reglas.validarClave("admin123"))

        assertNotNull(Reglas.validarTexto("ab", 3, "Nombre"))
        assertNull(Reglas.validarTexto("Carlos", 3, "Nombre"))

        assertNotNull(Reglas.validarPpm(""))
        assertNotNull(Reglas.validarPpm("15.0"))
        assertNull(Reglas.validarPpm("3,50"))
        assertEquals(3.5, Reglas.leerPpm("3,50")!!, 0.01)
    }

    @Test
    fun `polimorfismo de ProtocoloCloro retorna pasos diferenciados`() {
        val normal: ProtocoloCloro = FabricaProtocoloCloro.crear(4.0)
        val advertencia: ProtocoloCloro = FabricaProtocoloCloro.crear(2.4)
        val critico: ProtocoloCloro = FabricaProtocoloCloro.crear(6.8)

        assertTrue(normal is ProtocoloNormal)
        assertFalse(normal.requiereCierreSupervisor())

        assertTrue(advertencia is ProtocoloAdvertencia)
        assertTrue(advertencia.requiereCierreSupervisor())

        assertTrue(critico is ProtocoloCritico)
        assertEquals(5, critico.pasosOperativos().size)
    }
}