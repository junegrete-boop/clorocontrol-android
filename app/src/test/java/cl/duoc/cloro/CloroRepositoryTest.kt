package cl.duoc.cloro

import cl.duoc.cloro.data.remote.*
import cl.duoc.cloro.data.repository.CloroRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class CloroRepositoryTest {

    private val usuariosApi: UsuariosApi = mockk()
    private val puntosApi: PuntosApi = mockk()
    private val medicionesApi: MedicionesApi = mockk()
    private val alertasApi: AlertasApi = mockk()
    private val climaApi: ClimaExternalApi = mockk()

    private val repository = CloroRepository(
        usuariosApi, puntosApi, medicionesApi, alertasApi, climaApi
    )

    @Test
    fun `login exitoso retorna usuario`() = runTest {
        val esperado = UsuarioDto(1L, "Supervisor", "supervisor@demo.cl", "super123", "SUPERVISOR")
        coEvery { usuariosApi.login(LoginRequest("supervisor@demo.cl", "super123")) } returns Response.success(esperado)

        val resultado = repository.login("supervisor@demo.cl", "super123")

        assertNotNull(resultado)
        assertEquals("SUPERVISOR", resultado?.rol)
    }

    @Test
    fun `login fallido retorna null`() = runTest {
        val errorBody = "Unauthorized".toResponseBody("text/plain".toMediaType())
        coEvery { usuariosApi.login(any()) } returns Response.error(401, errorBody)

        val resultado = repository.login("malo@demo.cl", "000")

        assertNull(resultado)
    }

    @Test
    fun `gestion completa de usuarios registro recuperacion y perfil`() = runTest {
        val nuevo = UsuarioDto(4L, "Admin", "admin@demo.cl", "admin123", "ADMINISTRADOR")
        coEvery { usuariosApi.crear(nuevo) } returns Response.success(nuevo)
        coEvery { usuariosApi.recuperarPassword(RecuperarPasswordRequest("admin@demo.cl", "nueva123")) } returns Response.success(nuevo)
        coEvery { usuariosApi.actualizar(4L, nuevo) } returns nuevo
        coEvery { usuariosApi.eliminar(4L) } returns Response.success(Unit)

        assertEquals("ADMINISTRADOR", repository.registrarUsuario(nuevo)?.rol)
        assertTrue(repository.recuperarPassword("admin@demo.cl", "nueva123"))
        assertEquals("Admin", repository.actualizarUsuario(4L, nuevo).nombre)
        assertTrue(repository.eliminarUsuario(4L))
    }

    @Test
    fun `CRUD de puntos llama a los endpoints correctos`() = runTest {
        val punto = PuntoDto(1L, "Estanque 1", "Granja Norte")
        coEvery { puntosApi.listar() } returns listOf(punto)
        coEvery { puntosApi.crear(punto) } returns punto
        coEvery { puntosApi.actualizar(1L, punto) } returns punto
        coEvery { puntosApi.eliminar(1L) } returns Response.success(Unit)

        assertEquals(1, repository.listarPuntos().size)
        assertEquals("Estanque 1", repository.crearPunto(punto).nombre)
        assertEquals(1L, repository.actualizarPunto(1L, punto).id)
        assertTrue(repository.eliminarPunto(1L))
    }

    @Test
    fun `CRUD de mediciones crea lista actualiza y elimina`() = runTest {
        val medicion = MedicionDto(10L, 1L, 3.5, "NORMAL")
        coEvery { medicionesApi.listar() } returns listOf(medicion)
        coEvery { medicionesApi.listarPorPunto(1L) } returns listOf(medicion)
        coEvery { medicionesApi.crear(medicion) } returns medicion
        coEvery { medicionesApi.actualizar(10L, medicion) } returns medicion
        coEvery { medicionesApi.eliminar(10L) } returns Response.success(Unit)

        assertEquals(1, repository.listarMediciones().size)
        assertEquals(1, repository.listarMedicionesPorPunto(1L).size)
        assertEquals(3.5, repository.crearMedicion(medicion).ppm, 0.01)
        assertEquals("NORMAL", repository.actualizarMedicion(10L, medicion).estado)
        assertTrue(repository.eliminarMedicion(10L))
    }

    @Test
    fun `flujo completo de alertas crea registra accion cierra y elimina`() = runTest {
        val alerta = AlertaDto(5L, 1L, 10L, "CRITICO", "ABIERTA")
        val alertaConAccion = alerta.copy(accionCorrectiva = "Ajustar bomba", responsableAccion = "operario@demo.cl")
        val alertaCerrada = alertaConAccion.copy(estado = "CERRADA")

        coEvery { alertasApi.listar() } returns listOf(alerta)
        coEvery { alertasApi.crear(alerta) } returns alerta
        coEvery { alertasApi.registrarAccion(5L, AccionRequest("Ajustar bomba", "operario@demo.cl")) } returns alertaConAccion
        coEvery { alertasApi.cerrar(5L) } returns alertaCerrada
        coEvery { alertasApi.eliminar(5L) } returns Response.success(Unit)

        assertEquals(1, repository.listarAlertas().size)
        assertEquals("CRITICO", repository.crearAlerta(alerta).tipo)
        assertEquals("Ajustar bomba", repository.registrarAccionAlerta(5L, "Ajustar bomba", "operario@demo.cl").accionCorrectiva)
        assertEquals("CERRADA", repository.cerrarAlerta(5L).estado)
        assertTrue(repository.eliminarAlerta(5L))
    }

    @Test
    fun `obtenerClimaActual consume API externa Open-Meteo`() = runTest {
        coEvery { climaApi.obtenerClimaActual() } returns ClimaResponse(CurrentWeather(26.5, 11.2, "2026-12-01T15:00"))

        val clima = repository.obtenerClimaActual()

        assertEquals(26.5, clima.temperature, 0.01)
        coVerify(exactly = 1) { climaApi.obtenerClimaActual() }
    }
}