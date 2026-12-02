# 1. Nombre del Proyecto
**CloroControl** – Monitoreo de Cloro Libre en Planta y Granjas (DSY1105)

## 2. Integrantes
* Julio Gustavo Negrete Figueroa
* [Nombre y Apellido de tu compañero/a]
* **Equipo:** N° [Tu número de equipo]

## 3. Funcionalidades
* Inicio de sesión con roles (`OPERARIO`, `SUPERVISOR`, `JEFATURA`) conectado a microservicio propio.
* Gestión de puntos de control de cloro por granja y visualización de gráficos históricos.
* Registro de mediciones en ppm con geolocalización GPS y clasificación automática (`NORMAL`, `ADVERTENCIA`, `CRITICO`).
* Generación automática de alertas, registro de acciones correctivas y cierre validado por supervisor.
* Consulta de condiciones climáticas ambientales en tiempo real mediante API externa (Open-Meteo).
* Pruebas unitarias automatizadas con JUnit 4 y MockK.

## 4. Endpoints Utilizados
### Microservicios Propios (Spring Boot + MySQL)
| Microservicio | Puerto | Método y Endpoint | Descripción |
| :--- | :--- | :--- | :--- |
| ms-usuarios | `8081` | `POST /api/usuarios/login` | Autenticación de usuario y rol |
| ms-usuarios | `8081` | `GET, POST, PUT, DELETE /api/usuarios` | CRUD de usuarios |
| ms-puntos | `8082` | `GET, POST, PUT, DELETE /api/puntos` | CRUD de puntos de medición |
| ms-mediciones | `8083` | `GET, POST, PUT, DELETE /api/mediciones` | CRUD de lecturas de cloro y GPS |
| ms-mediciones | `8083` | `GET /api/mediciones/punto/{puntoId}` | Historial de lecturas por punto |
| ms-alertas | `8084` | `GET, POST, DELETE /api/alertas` | Gestión de alertas fuera de rango |
| ms-alertas | `8084` | `PUT /api/alertas/{id}/accion` | Registro de acción correctiva |
| ms-alertas | `8084` | `PUT /api/alertas/{id}/cerrar` | Cierre de alerta por supervisor |

### API Externa
* **Open-Meteo Weather API:** `GET https://api.open-meteo.com/v1/forecast?latitude=-33.6891&longitude=-71.2153&current_weather=true` (Temperatura y velocidad del viento en planta).

## 5. Pasos para Ejecutar
1. Iniciar **Apache** y **MySQL** en XAMPP y ejecutar `seed.sql` del repositorio backend.
2. Levantar los 4 microservicios en IntelliJ IDEA (`8081`, `8082`, `8083`, `8084`).
3. Abrir `CloroControl` en Android Studio, sincronizar Gradle y ejecutar en un emulador Android (API 26+).
4. Ingresar con `operario@demo.cl` / `operario123` o `supervisor@demo.cl` / `super123`.

## 6. Captura del APK Firmado y `.jks`
* **Llave de firma:** `app/keystore/clorocontrol-release.jks`
* **Ejecutable firmado:** `app/release/app-release.apk`
* **Tablero Trello:** [Pega aquí el enlace público de tu tablero Trello]

![Evidencia APK Firmado](docs/evidencia_apk.png)