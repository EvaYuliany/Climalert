# Climalert

Sistema de monitoreo climático y envío automático de alertas. Es un servicio autónomo, sin interfaz gráfica, que:

1. Se conecta periódicamente a [WeatherAPI](https://www.weatherapi.com/docs/) (`/current.json`) para una ubicación fija (por defecto "Buenos Aires"), y guarda cada lectura localmente para registro histórico.
2. Analiza la última lectura disponible y genera una alerta cuando la temperatura supera los 35°C y la humedad supera el 60% simultáneamente.
3. Ante una alerta, envía un correo con el detalle completo del clima a `admin@clima.com`, `emergencias@clima.com` y `meteorologia@clima.com`.

## Stack

- Java 21, Spring Boot 3.3 (Maven)
- Spring Data JPA + H2 (archivo local `./data/climalert.db`) para el historial de lecturas y alertas
- Spring Mail (JavaMailSender) para el envío de notificaciones
- `@Scheduled` para los jobs periódicos (fetch cada 5 minutos, evaluación de alertas cada 1 minuto)

## Estructura del proyecto

```
src/main/java/com/climalert/
  controller/     WeatherController, AlertController
  service/        WeatherService, AlertService
  model/          WeatherReading, Alert
  repository/     WeatherReadingRepository, AlertRepository
  client/         WeatherApiClient, dto/ (DTOs de WeatherAPI)
  notification/   EmailNotificationService
  config/         WeatherApiProperties, RestClientConfig
```

Las carpetas se agruparon siguiendo la convención por capas **Controller → Service → Model**, adaptada a que Climalert es un servicio que no expone API HTTP:

- **`controller/`** — puntos de entrada de cada flujo del sistema. Como no hay un cliente HTTP que dispare las acciones, el rol de "recibir una solicitud y arrancar un caso de uso" lo cumplen los métodos `@Scheduled` (`WeatherController` dispara la ingesta cada 5 minutos, `AlertController` dispara la evaluación cada 1 minuto). No contienen lógica de negocio: solo delegan al `service` correspondiente.
- **`service/`** — la lógica de negocio en sí: `WeatherService` sabe cómo pedirle el clima al `client` y guardarlo; `AlertService` sabe cómo decidir si una lectura es crítica (`temperatura > 35°C` **y** `humedad > 60%` simultáneamente), persistir la alerta y disparar la notificación. Al separarla de `controller`, esta lógica queda testeable con JUnit/Mockito sin necesitar el scheduler de Spring (ver `AlertServiceTest`).
- **`model/`** — las entidades persistentes (`WeatherReading`, `Alert`), es decir el estado del dominio, sin comportamiento de negocio ni dependencias de Spring/JPA más allá de las anotaciones de mapeo.
- **`repository/`** — acceso a datos vía Spring Data JPA, separado de `service` para que la lógica de negocio no dependa de detalles de persistencia (consultas, SQL, etc.).
- **`client/`** — capa anticorrupción hacia WeatherAPI: aísla el formato JSON externo (DTOs) detrás de una interfaz simple (`WeatherApiClient`), para que el resto de la app nunca dependa del contrato de un proveedor externo.
- **`notification/`** y **`config/`** — infraestructura transversal (envío de mail, configuración externalizada) que no pertenece a ninguna de las capas anteriores.

## Configuración

Variables de entorno a definir antes de ejecutar. Sin ellas, la app arranca pero falla al llamar a WeatherAPI o al enviar mails (`application.properties` las referencia con placeholders `REPLACE_WITH_...` como valor por defecto).

| Variable | Descripción | Dónde se usa |
|---|---|---|
| `WEATHERAPI_KEY` | API key de WeatherAPI. Se obtiene creando una cuenta gratuita en https://www.weatherapi.com/  y copiando la key desde el dashboard. | `weatherapi.key` → query param `key` en cada llamada a `/current.json` (`WeatherApiClient`) |
| `MAIL_HOST` | Host del servidor SMTP saliente. Por defecto `smtp.gmail.com`; con un sandbox de pruebas (ej. Mailtrap) va el host que provee esa herramienta. | `spring.mail.host` |
| `MAIL_PORT` | Puerto SMTP. Por defecto `587` (STARTTLS). | `spring.mail.port` |
| `MAIL_USERNAME` | Cuenta de correo que figura como remitente. Con Gmail es la dirección completa; con Mailtrap es el usuario que asigna el sandbox. | `spring.mail.username` y también el `From:` del mail (`EmailNotificationService`) |
| `MAIL_PASSWORD` | Credencial de esa cuenta. **No es la contraseña normal de la cuenta**: con Gmail hay que generar una "contraseña de aplicación" (requiere verificación en 2 pasos activada); con Mailtrap es el password que te da el sandbox. | `spring.mail.password` |

Los destinatarios de las alertas (`admin@clima.com`, `emergencias@clima.com`, `meteorologia@clima.com`) y la ubicación consultada (`weatherapi.location=Buenos Aires`) están fijos en el código/properties, no requieren variables de entorno.

Ejemplo de seteo en PowerShell antes de `mvn spring-boot:run`:

```powershell
$env:WEATHERAPI_KEY = "api_key_de_weatherapi"
$env:MAIL_HOST = "sandbox.smtp.mailtrap.io"
$env:MAIL_PORT = "2525"
$env:MAIL_USERNAME = "usuario_smtp"
$env:MAIL_PASSWORD = "password_smtp"
```

## Ejecución

```
mvn spring-boot:run
```

La consola H2 queda disponible en `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/climalert.db`, usuario `sa`, sin contraseña) para inspeccionar las tablas `weather_reading` y `alert`.

## Tests

```
mvn test
```
