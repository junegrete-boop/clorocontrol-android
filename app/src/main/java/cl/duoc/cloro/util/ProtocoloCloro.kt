package cl.duoc.cloro.util

abstract class ProtocoloCloro(val ppm: Double) {
    abstract fun tituloProtocolo(): String
    abstract fun pasosOperativos(): List<String>
    abstract fun requiereCierreSupervisor(): Boolean

    open fun resumen(): String = "${tituloProtocolo()} (${Reglas.formato(ppm)} ppm)"
}

class ProtocoloNormal(ppm: Double) : ProtocoloCloro(ppm) {
    override fun tituloProtocolo(): String = "Protocolo de Monitoreo Rutinario"
    override fun pasosOperativos(): List<String> = listOf(
        "Mantener frecuencia estándar de muestreo",
        "Registrar lectura en bitácora digital"
    )
    override fun requiereCierreSupervisor(): Boolean = false
}

class ProtocoloAdvertencia(ppm: Double, private val desviacion: String) : ProtocoloCloro(ppm) {
    override fun tituloProtocolo(): String = "Protocolo Preventivo ($desviacion)"
    override fun pasosOperativos(): List<String> = if (desviacion == "INSUFICIENTE") listOf(
        "Verificar caudal del dosificador de cloro",
        "Realizar contramuestra en 15 minutos",
        "Registrar ajuste preventivo en el sistema"
    ) else listOf(
        "Revisar válvula reguladora de inyección",
        "Verificar mezcla en estanque de distribución",
        "Realizar contramuestra en 15 minutos"
    )
    override fun requiereCierreSupervisor(): Boolean = true
}

class ProtocoloCritico(ppm: Double, private val desviacion: String) : ProtocoloCloro(ppm) {
    override fun tituloProtocolo(): String = "Protocolo de Emergencia ($desviacion)"
    override fun pasosOperativos(): List<String> = if (desviacion == "INSUFICIENTE") listOf(
        "Informar de inmediato al supervisor de turno",
        "Verificar con una segunda lectura en terreno",
        "Revisar bomba dosificadora y nivel de hipoclorito",
        "Corregir la dosificación y registrar la acción",
        "Ejecutar nueva medición y confirmar rango normal (3–5 ppm)"
    ) else listOf(
        "Informar de inmediato al supervisor de turno",
        "Suspender temporalmente la dosificación de cloro",
        "Purgar o diluir la línea de agua afectada",
        "Registrar la acción correctiva aplicada",
        "Ejecutar nueva medición y confirmar rango normal (3–5 ppm)"
    )
    override fun requiereCierreSupervisor(): Boolean = true
}

object FabricaProtocoloCloro {
    fun crear(ppm: Double): ProtocoloCloro {
        val desviacion = Reglas.tipoDesviacion(ppm)
        return when (Reglas.clasificar(ppm)) {
            Reglas.Estado.NORMAL -> ProtocoloNormal(ppm)
            Reglas.Estado.ADVERTENCIA -> ProtocoloAdvertencia(ppm, desviacion)
            Reglas.Estado.CRITICO -> ProtocoloCritico(ppm, desviacion)
        }
    }
}