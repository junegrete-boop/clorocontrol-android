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

        val admin = UsuarioDto(4L, "Admin", "admin@demo.cl", "admin123", "ADMINISTRADOR")
        coEvery { repository.login("admin@demo.cl", "admin123") } returns admin

        viewModel.iniciarSesion("admin@demo.cl", "admin123")
        advanceUntilIdle()

        assertEquals("ADMINISTRADOR", viewModel.uiState.value.usuarioActual?.rol)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `CRUD de puntos crea actualiza y elimina en estado remoto`() = runTest {
        val creado = PuntoDto(1L, "Pozo Norte", "Granja 1", "Sector A")
        val editado = creado.copy(nombre = "Pozo Norte Editado")

        coEvery { repository.crearPunto(any()) } returns creado
        coEvery { repository.listarPuntos() } returns listOf(creado)

        viewModel.crearPunto("Pozo Norte", "Granja 1", "Sector A")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.puntos.size)

        coEvery { repository.actualizarPunto(1L, any()) } returns editado
        coEvery { repository.listarPuntos() } returns listOf(editado)

        viewModel.actualizarPunto(1L, "Pozo Norte Editado", "Granja 1", "Sector A")
        advanceUntilIdle()
        assertEquals("Pozo Norte Editado", viewModel.uiState.value.puntos.first().nombre)

        coEvery { repository.eliminarPunto(1L) } returns true
        coEvery { repository.listarPuntos() } returns emptyList()

        viewModel.eliminarPunto(1L)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.puntos.isEmpty())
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
    fun `cerrarAlerta bloquea a OPERARIO y permite a ADMINISTRADOR con accion correctiva`() = runTest {
        val operario = UsuarioDto(1L, "Op", "operario@demo.cl", "operario123", "OPERARIO")
        val admin = UsuarioDto(4L, "Adm", "admin@demo.cl", "admin123", "ADMINISTRADOR")
        val alerta = AlertaDto(5L, 1L, 99L, "CRITICO", "ABIERTA", accionCorrectiva = "Se calibró dosificador")

        coEvery { repository.login("operario@demo.cl", "operario123") } returns operario
        viewModel.iniciarSesion("operario@demo.cl", "operario123")
        advanceUntilIdle()

        viewModel.cerrarAlerta(alerta)
        assertNotNull(viewModel.uiState.value.error)

        coEvery { repository.login("admin@demo.cl", "admin123") } returns admin
        coEvery { repository.cerrarAlerta(5L) } returns alerta.copy(estado = "CERRADA")
        coEvery { repository.listarAlertas() } returns listOf(alerta.copy(estado = "CERRADA"))

        viewModel.iniciarSesion("admin@demo.cl", "admin123")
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


    @Test
    fun `crearPunto rechaza nombre vacio`() {
        viewModel.crearPunto("", "Granja Norte", "Sector A")

        assertEquals(
            "Nombre y granja son obligatorios",
            viewModel.uiState.value.error
        )

        coVerify(exactly = 0) { repository.crearPunto(any()) }
    }

    @Test
    fun `registrarAccionCorrectiva rechaza accion vacia`() {
        viewModel.registrarAccionCorrectiva(5L, "")

        assertEquals(
            "Describe la acción correctiva",
            viewModel.uiState.value.error
        )

        coVerify(exactly = 0) {
            repository.registrarAccionAlerta(any(), any(), any())
        }
    }

    @Test
    fun `cerrarAlerta rechaza usuario sin permisos`() {
        val alerta = AlertaDto(
            5L,
            1L,
            99L,
            "CRITICO",
            "ABIERTA",
            accionCorrectiva = "Se corrigio el problema"
        )

        viewModel.cerrarAlerta(alerta)

        assertEquals(
            "Solo Supervisor, Jefatura o Administrador puede cerrar alertas",
            viewModel.uiState.value.error
        )

        coVerify(exactly = 0) {
            repository.cerrarAlerta(any())
        }
    }

}