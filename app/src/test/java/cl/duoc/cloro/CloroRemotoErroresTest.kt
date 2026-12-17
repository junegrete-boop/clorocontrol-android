package cl.duoc.cloro

import cl.duoc.cloro.data.remote.*
import cl.duoc.cloro.data.repository.CloroRepository
import cl.duoc.cloro.viewmodel.CloroRemotoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CloroRemotoErroresTest {

    private val repository: CloroRepository = mockk()
    private lateinit var viewModel: CloroRemotoViewModel

    private val error get() = viewModel.uiState.value.error

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = CloroRemotoViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login rechazado muestra credenciales incorrectas`() {
        coEvery { repository.login(any(), any()) } returns null
        viewModel.iniciarSesion("a@demo.cl", "mala123")
        assertEquals("Credenciales incorrectas", error)
        assertNull(viewModel.uiState.value.usuarioActual)
    }

    @Test
    fun `login sin red muestra error de conexion`() {
        coEvery { repository.login(any(), any()) } throws IOException("sin red")
        viewModel.iniciarSesion("a@demo.cl", "clave123")
        assertEquals("Error de conexión: sin red", error)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `crear punto sin nombre no llama al servidor`() {
        viewModel.crearPunto("", "Granja 1", "Norte")
        assertEquals("Nombre y granja son obligatorios", error)
        coVerify(exactly = 0) { repository.crearPunto(any()) }
    }

    @Test
    fun `eliminar punto rechazado informa el error`() {
        coEvery { repository.eliminarPunto(1L) } returns false
        viewModel.eliminarPunto(1L)
        assertEquals("No se pudo eliminar el punto", error)
    }

    @Test
    fun `actualizar medicion recalcula el estado`() {
        val original = MedicionDto(7L, 1L, 3.0, "NORMAL")
        val editada = original.copy(ppm = 7.0, estado = "CRITICO")
        coEvery { repository.actualizarMedicion(7L, editada) } returns editada
        coEvery { repository.listarMediciones() } returns listOf(editada)

        viewModel.actualizarMedicion(original, 7.0)

        assertEquals("CRITICO", viewModel.uiState.value.mediciones.first().estado)
    }

    @Test
    fun `actualizar medicion con ppm negativo se rechaza`() {
        viewModel.actualizarMedicion(MedicionDto(7L, 1L, 3.0), -1.0)
        assertEquals("El valor de ppm no puede ser negativo", error)
    }

    @Test
    fun `accion correctiva vacia se rechaza`() {
        viewModel.registrarAccionCorrectiva(5L, "   ")
        assertEquals("Describe la acción correctiva", error)
    }

    @Test
    fun `accion correctiva valida actualiza las alertas`() {
        val alerta = AlertaDto(5L, 1L, tipo = "CRITICO", accionCorrectiva = "Ajuste")
        coEvery { repository.registrarAccionAlerta(5L, "Ajuste", any()) } returns alerta
        coEvery { repository.listarAlertas() } returns listOf(alerta)

        viewModel.registrarAccionCorrectiva(5L, "Ajuste")

        assertEquals("Ajuste", viewModel.uiState.value.alertas.first().accionCorrectiva)
    }

    @Test
    fun `fallo al guardar medicion muestra el error`() {
        coEvery { repository.crearMedicion(any()) } throws IOException("sin red")
        viewModel.registrarMedicion(1L, 3.0, null, null, "2026-12-01T10:00")
        assertEquals("No se pudo guardar medición: sin red", error)
    }
}