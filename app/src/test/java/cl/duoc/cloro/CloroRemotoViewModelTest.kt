package cl.duoc.cloro

import cl.duoc.cloro.data.remote.*
import cl.duoc.cloro.data.repository.CloroRepository
import cl.duoc.cloro.viewmodel.CloroRemotoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CloroRemotoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: CloroRepository
    private lateinit var viewModel: CloroRemotoViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = CloroRemotoViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `clasificarPpm cubre todos los rangos posibles`() {
        assertEquals("INVALIDO", viewModel.clasificarPpm(-0.5))
        assertEquals("CRITICO", viewModel.clasificarPpm(1.5))
        assertEquals("ADVERTENCIA", viewModel.clasificarPpm(2.2))
        assertEquals("NORMAL", viewModel.clasificarPpm(3.5))
        assertEquals("ADVERTENCIA", viewModel.clasificarPpm(5.5))
        assertEquals("CRITICO", viewModel.clasificarPpm(6.8))
    }

    @Test
    fun `iniciarSesion valida campos vacios y credenciales`() = runTest {
        viewModel.iniciarSesion("", "")
        assertEquals("Ingresa correo y contraseña", viewModel.uiState.value.error)

        val supervisor = UsuarioDto(2L, "Supervisor", "supervisor@demo.cl", "super123", "SUPERVISOR")
        coEvery { repository.login("supervisor@demo.cl", "super123") } returns supervisor

        viewModel.iniciarSesion("supervisor@demo.cl", "super123")
        advanceUntilIdle()

        assertEquals("SUPERVISOR", viewModel.uiState.value.usuarioActual?.rol)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `sincronizarTodo carga puntos mediciones alertas y clima`() = runTest {
        coEvery { repository.listarPuntos() } returns listOf(PuntoDto(1L, "Pozo 1", "Granja 1"))
        coEvery { repository.listarMediciones() } returns listOf(MedicionDto(1L, 1L, 3.0, "NORMAL"))
        coEvery { repository.listarAlertas() } returns emptyList()
        coEvery { repository.obtenerClimaActual() } returns CurrentWeather(22.0, 9.0, "2026-12-01T14:00")

        viewModel.sincronizarTodo()
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.puntos.size)
        assertEquals(1, viewModel.uiState.value.mediciones.size)
        assertEquals(22.0, viewModel.uiState.value.clima?.temperature)
    }

    @Test
    fun `registrarMedicion critica genera alerta automaticamente`() = runTest {
        val medicionCreada = MedicionDto(99L, 1L, 6.8, "CRITICO")
        val alertaCreada = AlertaDto(10L, 1L, 99L, "CRITICO", "ABIERTA")

        coEvery { repository.crearMedicion(any()) } returns medicionCreada
        coEvery { repository.crearAlerta(any()) } returns alertaCreada
        coEvery { repository.listarMediciones() } returns listOf(medicionCreada)
        coEvery { repository.listarAlertas() } returns listOf(alertaCreada)

        viewModel.registrarMedicion(1L, 6.8, -33.68, -71.21, "2026-12-01T16:00")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.crearAlerta(any()) }
        assertEquals(1, viewModel.uiState.value.alertas.size)
    }

    @Test
    fun `registrarMedicion negativa rechaza sin llamar al microservicio`() = runTest {
        viewModel.registrarMedicion(1L, -2.0, null, null, "2026-12-01")

        assertEquals("El valor de ppm no puede ser negativo", viewModel.uiState.value.error)
        coVerify(exactly = 0) { repository.crearMedicion(any()) }
    }

    @Test
    fun `cerrarAlerta bloquea a OPERARIO y permite a SUPERVISOR con accion correctiva`() = runTest {
        val operario = UsuarioDto(1L, "Op", "operario@demo.cl", "operario123", "OPERARIO")
        val supervisor = UsuarioDto(2L, "Sup", "supervisor@demo.cl", "super123", "SUPERVISOR")
        val alerta = AlertaDto(5L, 1L, 99L, "CRITICO", "ABIERTA", accionCorrectiva = "Se calibró dosificador")

        coEvery { repository.login("operario@demo.cl", "operario123") } returns operario
        viewModel.iniciarSesion("operario@demo.cl", "operario123")
        advanceUntilIdle()

        viewModel.cerrarAlerta(alerta)
        assertEquals("Solo Supervisor o Jefatura puede cerrar alertas", viewModel.uiState.value.error)

        coEvery { repository.login("supervisor@demo.cl", "super123") } returns supervisor
        coEvery { repository.cerrarAlerta(5L) } returns alerta.copy(estado = "CERRADA")
        coEvery { repository.listarAlertas() } returns listOf(alerta.copy(estado = "CERRADA"))

        viewModel.iniciarSesion("supervisor@demo.cl", "super123")
        advanceUntilIdle()
        viewModel.cerrarAlerta(alerta)
        advanceUntilIdle()

        assertEquals("CERRADA", viewModel.uiState.value.alertas.first().estado)
    }

    @Test
    fun `eliminarMedicion actualiza listado remoto`() = runTest {
        coEvery { repository.eliminarMedicion(99L) } returns true
        coEvery { repository.listarMediciones() } returns emptyList()

        viewModel.eliminarMedicion(99L)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.mediciones.isEmpty())
    }
}