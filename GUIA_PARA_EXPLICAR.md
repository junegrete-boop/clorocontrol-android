# Guía para explicar CloroControl (súper simple)

## La idea en una frase
La app pide lecturas de cloro a una **API simulada**, las guarda en una **base de datos del teléfono (Room)**
y las muestra en pantallas. Si una lectura sale de rango, crea una **alerta** y manda una **notificación**.

## Carpetas (paquetes) y para qué sirve cada una
```
cl.duoc.cloro
├── MainActivity.kt        → lo primero que abre Android
├── data/                  → todo lo que tiene que ver con DATOS
│   ├── Datos.kt           → base de datos Room (tablas y consultas) + usuarios y puntos ficticios
│   └── ApiSimulada.kt     → API falsa que inventa una lectura por punto
├── util/                  → herramientas y reglas (no tienen pantalla)
│   ├── Reglas.java        → JAVA: clasifica Normal/Advertencia/Crítico y valida formularios
│   ├── NotificationHelper.java → JAVA: notificaciones del teléfono
│   └── Ayudas.kt          → formato de fechas y ppm, colores
├── viewmodel/             → el "cerebro" de la app
│   └── AppViewModel.kt    → guarda el estado y habla con la base de datos y la API
└── ui/                    → todo lo que SE VE (interfaz de usuario)
    ├── Navegacion.kt      → mapa de pantallas
    ├── LoginScreen.kt     → inicio de sesión
    ├── MainScreen.kt      → barra de arriba, pestañas y pestaña Panel
    ├── PuntoScreen.kt     → detalle de un punto con gráfico
    ├── AlertasScreen.kt   → lista y detalle de alertas + formulario de acción
    ├── RegistrarScreen.kt → registrar medición a mano (GPS)
    ├── AnalisisScreen.kt  → promedio, máximo, mínimo y comparaciones
    └── Componentes.kt     → piezas chicas de pantalla que se repiten
```
Frase para la defensa: "Separé el proyecto en **data** (datos), **util** (reglas y herramientas),
**viewmodel** (estado) y **ui** (pantallas), para que cada cosa esté en su lugar."

## Flujo de una medición crítica
1. Cada 20 s el ViewModel le pide lecturas a `ApiSimulada`.
2. `Reglas.clasificar()` dice si es Normal, Advertencia o Crítico.
3. Se guarda en Room. Si no es normal y no hay alerta abierta del mismo tipo, se crea una **alerta**.
4. Llega una **notificación** y las pantallas se actualizan solas.
5. El operario registra una **acción correctiva**.
6. El supervisor **cierra** la alerta (necesita una acción y una última medición normal).

## Dónde está cada requisito
| Requisito | Dónde |
|---|---|
| Material 3 | `MaterialTheme` en `MainActivity.kt` y todos los componentes de `ui/` |
| Formularios validados | Login, Registrar y Acción + `Reglas.java` |
| Navegación | `ui/Navegacion.kt` |
| Gestión de estado | `AppViewModel.kt` |
| Almacenamiento local | `Datos.kt` (Room) + SharedPreferences (sesión) |
| Recursos nativos | GPS (`RegistrarScreen.kt`) y notificaciones (`NotificationHelper.java`) |
| Animaciones | `MainScreen.kt`: `Crossfade` (cambio de pestaña), `animateIntAsState` (números del panel), `animateColorAsState` (color de cada punto) y `AnimatedVisibility` (aviso sin conexión) |
| API | `ApiSimulada.kt` |
| Java | `Reglas.java` y `NotificationHelper.java` |

## Demo en vivo
- Botón de **nube** (arriba) = apaga el internet simulado. Registra una medición, vuelve a conectar y se sincroniza.
- Registra **1,5** o **6,8 ppm** y se crea una alerta crítica con notificación.
- Entra como `supervisor@demo.cl` para cerrar alertas.
