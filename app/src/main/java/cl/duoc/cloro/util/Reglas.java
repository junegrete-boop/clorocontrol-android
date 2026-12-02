package cl.duoc.cloro.util;

import android.util.Patterns;
import java.util.Locale;

/**
 * Reglas del negocio escritas en Java:
 *  1) Clasificar el cloro en Normal / Advertencia / Crítico
 *  2) Validar lo que escribe el usuario en los formularios
 */
public final class Reglas {

    private Reglas() { }

    // Los 3 estados posibles de una medición
    public enum Estado {
        NORMAL("Normal"), ADVERTENCIA("Advertencia"), CRITICO("Crítico");

        private final String nombre;
        Estado(String nombre) { this.nombre = nombre; }
        public String getNombre() { return nombre; }
    }

    // Rangos (ppm): Normal 3-5 | Advertencia 2-3 y 5-6 | Crítico < 2 o > 6
    public static final double NORMAL_MIN = 3.0;
    public static final double NORMAL_MAX = 5.0;
    public static final double ADVERTENCIA_MIN = 2.0;
    public static final double ADVERTENCIA_MAX = 6.0;

    public static Estado clasificar(double ppm) {
        if (ppm >= NORMAL_MIN && ppm <= NORMAL_MAX) return Estado.NORMAL;
        if (ppm >= ADVERTENCIA_MIN && ppm <= ADVERTENCIA_MAX) return Estado.ADVERTENCIA;
        return Estado.CRITICO;
    }

    /** "INSUFICIENTE" (muy bajo), "EXCESIVO" (muy alto) o "NINGUNA". */
    public static String tipoDesviacion(double ppm) {
        if (ppm < NORMAL_MIN) return "INSUFICIENTE";
        if (ppm > NORMAL_MAX) return "EXCESIVO";
        return "NINGUNA";
    }

    public static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /** Siempre 2 decimales con coma: 3,50 */
    public static String formato(double v) {
        return String.format(new Locale("es", "CL"), "%.2f", v);
    }

    // ---------- Validaciones: devuelven el mensaje de error, o null si todo está bien ----------

    public static String validarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) return "Ingresa tu correo";
        if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) return "Correo no válido";
        return null;
    }

    public static String validarClave(String clave) {
        if (clave == null || clave.isEmpty()) return "Ingresa tu contraseña";
        if (clave.length() < 6) return "Mínimo 6 caracteres";
        return null;
    }

    public static String validarTexto(String texto, int largoMinimo, String campo) {
        if (texto == null || texto.trim().isEmpty()) return campo + " es obligatorio";
        if (texto.trim().length() < largoMinimo) return campo + " debe tener al menos " + largoMinimo + " caracteres";
        return null;
    }

    /** Acepta de 0 a 10 ppm, con coma o punto (3,5 / 3.50). */
    public static String validarPpm(String texto) {
        if (texto == null || texto.trim().isEmpty()) return "Ingresa el nivel de cloro";
        if (!texto.trim().matches("^\\d{1,2}([.,]\\d{1,2})?$")) return "Formato no válido (ej: 3,50)";
        Double v = leerPpm(texto);
        if (v == null || v > 10.0) return "Debe estar entre 0,00 y 10,00 ppm";
        return null;
    }

    public static Double leerPpm(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (Exception e) {
            return null;
        }
    }
}
