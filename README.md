# Notifications Library

Librería Java para enviar notificaciones de forma unificada por varios canales (Email, SMS, Push). Diseñada para ser agnóstica a frameworks, configurable solo por código y extensible sin modificar código existente.

**Requisitos:** Java 21+

---

## Instalación

### Maven

Instala la librería en el repositorio local:

```bash
mvn clean install
```

En tu proyecto, añade la dependencia:

```xml
<dependency>
    <groupId>com.messaging.notifications</groupId>
    <artifactId>notifications-library</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### Gradle

Si publicas la librería en un repositorio Maven (local o remoto), en tu `build.gradle`:

```groovy
repositories {
    mavenLocal()   // o el repositorio donde hayas publicado el JAR
}

dependencies {
    implementation 'com.messaging.notifications:notifications-library:1.0-SNAPSHOT'
}
```

Para compilar y ejecutar tests del propio proyecto de la librería:

```bash
./mvnw clean test
```

---

## Quick Start

Configuración y envío en código, sin archivos de configuración externos:

```java
import com.messaging.notifications.api.*;
import com.messaging.notifications.model.*;

// 1. Crear el servicio configurando al menos un canal
NotificationService service = NotificationServiceBuilder.create()
    .emailChannel(EmailChannelConfig.builder().apiKey("your-api-key").build())
    .build();

// 2. Construir la petición y enviar
EmailRequest request = EmailRequest.builder("user@example.com", "Asunto", "Cuerpo del mensaje").build();
NotificationResult result = service.sendEmail(request);

// 3. Comprobar el resultado (sin excepciones en el flujo normal)
if (result.isSuccess()) {
    System.out.println("Enviado. Id: " + result.getExternalId());
} else {
    System.out.println("Error: " + result.getStatus() + " - " + result.getMessage());
    if (result.getStatus() == ResultStatus.VALIDATION_ERROR) {
        result.getValidationErrors().forEach(System.out::println);
    }
}
```

---

## Configuración de canales y proveedores

Toda la configuración se hace en código Java. No se usan ficheros YAML ni `*.properties`.

### Builder

`NotificationServiceBuilder` es el único punto de entrada para construir un `NotificationService`:

- **`create()`** – Inicia el builder.
- **`emailChannel(EmailChannelConfig config)`** – Registra el canal Email.
- **`smsChannel(SmsChannelConfig config)`** – Registra el canal SMS.
- **`pushChannel(PushChannelConfig config)`** – Registra el canal Push.
- **`executor(Executor executor)`** – Opcional: executor para los métodos `*Async`.
- **`build()`** – Crea el servicio. Debe estar configurado al menos un canal.

### Email

Configuración tipo SendGrid (simulado):

```java
EmailChannelConfig config = EmailChannelConfig.builder()
    .apiKey("your-sendgrid-api-key")
    .simulateSendFailure(false)   // true para simular fallo de envío (tests)
    .build();

NotificationServiceBuilder.create().emailChannel(config).build();
```

### SMS

Configuración tipo Twilio (simulado):

```java
SmsChannelConfig config = SmsChannelConfig.builder()
    .accountSid("your-account-sid")
    .authToken("your-auth-token")
    .simulateSendFailure(false)
    .build();

NotificationServiceBuilder.create().smsChannel(config).build();
```

### Push

Configuración tipo FCM (simulado):

```java
PushChannelConfig config = PushChannelConfig.builder()
    .serverKey("your-fcm-server-key")
    .simulateSendFailure(false)
    .build();

NotificationServiceBuilder.create().pushChannel(config).build();
```

### Varios canales a la vez

Puedes registrar los tres canales y usar el mismo servicio para todos:

```java
NotificationService service = NotificationServiceBuilder.create()
    .emailChannel(EmailChannelConfig.builder().apiKey("...").build())
    .smsChannel(SmsChannelConfig.builder().accountSid("...").authToken("...").build())
    .pushChannel(PushChannelConfig.builder().serverKey("...").build())
    .build();

service.sendEmail(emailRequest);
service.sendSms(smsRequest);
service.sendPush(pushRequest);
```

El cambio de proveedor (por ejemplo, otro backend para email) se hace cambiando la configuración en código al construir el servicio; el código que llama a `sendEmail` no cambia.

---

## Proveedores soportados

Los envíos están **simulados**: no hay llamadas HTTP reales. La librería se centra en la arquitectura y el diseño.

| Canal | Proveedor de referencia | Comportamiento actual |
|-------|-------------------------|------------------------|
| Email | SendGrid                | Simulado: log en consola + resultado éxito/fallo configurable |
| SMS   | Twilio                  | Simulado: log en consola + SID simulado |
| Push  | FCM                     | Simulado: log en consola + message id simulado |

Las credenciales (apiKey, accountSid, serverKey, etc.) se guardan en los objetos de configuración; en una versión futura con integraciones reales, esos mismos objetos alimentarían las llamadas HTTP.

---

## API Reference

### Punto de entrada

| Clase / interfaz | Descripción |
|------------------|-------------|
| `NotificationService` | Fachada: métodos para enviar por cada canal (sync y async). |
| `NotificationServiceBuilder` | Builder fluido para configurar canales y obtener un `NotificationService`. |

### NotificationService (interfaz)

- **`NotificationResult sendEmail(EmailRequest request)`** – Valida y envía email.
- **`NotificationResult sendSms(SmsRequest request)`** – Valida y envía SMS.
- **`NotificationResult sendPush(PushRequest request)`** – Valida y envía push.
- **`CompletableFuture<NotificationResult> sendEmailAsync(EmailRequest request)`** – Igual que `sendEmail` en otro hilo.
- **`CompletableFuture<NotificationResult> sendSmsAsync(SmsRequest request)`** – Igual que `sendSms` en otro hilo.
- **`CompletableFuture<NotificationResult> sendPushAsync(PushRequest request)`** – Igual que `sendPush` en otro hilo.

El servicio siempre valida antes de enviar. No se usan excepciones para errores de validación ni de envío; todo se refleja en `NotificationResult`.

### Request (modelos de entrada)

- **`EmailRequest`** – `EmailRequest.builder(to, subject, body).from(...).cc(...).bcc(...).build()`
- **`SmsRequest`** – `new SmsRequest(to, body)` (teléfono E.164, cuerpo).
- **`PushRequest`** – `PushRequest.builder(deviceToken, title, body).data(map).build()`

### Resultado

- **`NotificationResult`**
  - **`ResultStatus getStatus()`** – `SUCCESS`, `VALIDATION_ERROR` o `SEND_ERROR`.
  - **`boolean isSuccess()`** – `true` solo si `SUCCESS`.
  - **`String getMessage()`** – Mensaje de error (si aplica).
  - **`String getErrorCode()`** – Código opcional (p. ej. del proveedor).
  - **`String getExternalId()`** – Id externo en éxito (p. ej. message id).
  - **`List<String> getValidationErrors()`** – Lista de errores por campo cuando `status == VALIDATION_ERROR`.

- **`ResultStatus`** – Enum: `SUCCESS`, `VALIDATION_ERROR`, `SEND_ERROR`.

### Configuración por canal

- **`EmailChannelConfig`** – Builder: `apiKey`, `simulateSendFailure`.
- **`SmsChannelConfig`** – Builder: `accountSid`, `authToken`, `simulateSendFailure`.
- **`PushChannelConfig`** – Builder: `serverKey`, `simulateSendFailure`.

### Validación (contrato público)

- **`Validator<T>`** – Interfaz: `ValidationResult validate(T request)`.
- **`ValidationResult`** – `isValid()`, `getErrors()` (lista de mensajes). Usado por la librería; los canales no validan.

---

## Uso y extensión

- **Solo debes usar** las clases e interfaces de los paquetes **`api`**, **`model`**, **`channel`** (interfaz) y **`validation`** (interfaz y `ValidationResult`). No instancies implementaciones del paquete `internal`.
- **Añadir un nuevo canal:** implementar la interfaz `NotificationChannel`, un validador `Validator<YourRequest>`, un tipo de configuración y registrar el canal en el builder (o en una extensión del mismo). La fachada puede ganar un método `sendYourChannel(YourRequest)`.
- **Añadir un nuevo proveedor para un canal existente:** las implementaciones internas usan un contrato de “provider” por canal; una nueva implementación de ese contrato y una fábrica que la instancie según la configuración permiten cambiar de proveedor sin tocar el código cliente.

---

## Seguridad y buenas prácticas con credenciales

- **No hardcodees** API keys, tokens ni contraseñas en el código que subes a repositorios. Usa objetos de configuración (como `EmailChannelConfig`) pero rellena sus valores desde fuera del código.
- **En tiempo de ejecución**, obtén las credenciales desde:
  - Variables de entorno.
  - Un sistema de secretos (por ejemplo, un vault) o configuración inyectada por el entorno de ejecución.
- **En desarrollo**, puedes usar variables de entorno o un fichero local que no se versiona (y que esté en `.gitignore`), y leerlo solo en tu máquina para construir los `*ChannelConfig`.
- La librería no lee ficheros de configuración por sí misma; es responsabilidad del proyecto que la integra obtener las credenciales de forma segura y pasarlas a los builders de config.

---

## Uso de IA

Durante el desarrollo de esta librería se utilizaron herramientas de IA (por ejemplo, asistentes de código) para:

- **Generación de código inicial:** esqueletos de clases, tests unitarios y estructura de paquetes.
- **Redacción y revisión de documentación:** borradores del README y comentarios Javadoc.
- **Sugerencias de nombres y patrones:** coherencia de nombres y aplicación de Strategy/Factory/Builder.

Las **decisiones de diseño y arquitectura** (separación API vs internal, modelo de resultados sin excepciones, validación fuera de canales, API asíncrona como wrapper, ausencia de colas/reintentos) fueron tomadas de forma manual y alineadas con el plan del proyecto. La revisión final del código y de la documentación fue humana.


Este proyecto fue desarrollado con apoyo de herramientas de IA (ChatGPT / Cursor) utilizadas como asistente durante el proceso de desarrollo.  
Las decisiones de arquitectura, diseño y priorización fueron tomadas manualmente.

---

## Licencia

Según lo definido en el proyecto.
