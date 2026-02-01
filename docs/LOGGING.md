# Sistema de Logging

Este documento describe el sistema de logging implementado en la aplicacion.

## Configuracion

### Archivo de Configuracion

El sistema usa Logback con configuracion en `src/main/resources/logback-spring.xml`.

### Niveles de Log

| Nivel | Uso | Ejemplos |
|-------|-----|----------|
| `ERROR` | Errores que requieren atencion | Fallo de procesamiento, excepciones no manejadas |
| `WARN` | Situaciones potencialmente problematicas | Entidad duplicada, operacion invalida |
| `INFO` | Eventos importantes de negocio | Creacion de entidades, inicio/fin de procesos |
| `DEBUG` | Informacion detallada para desarrollo | Entrada a metodos, parametros de consulta |
| `TRACE` | Informacion muy detallada | Iteraciones, valores intermedios |

### Cuando Usar Cada Nivel

```java
// ERROR - Fallo critico
log.error("Document processing failed [processId={}, error={}]", processId, e.getMessage(), e);

// WARN - Problema no critico
log.warn("Entity not found [correlationId={}, message={}]", correlationId, ex.getMessage());

// INFO - Evento de negocio
log.info("Customer created successfully [id={}, name={}]", id, name);

// DEBUG - Detalle de operacion
log.debug("Finding customer by id [id={}]", id);

// TRACE - Detalle muy fino
log.trace("Processing tag [tag={}, type={}]", tag.getTag(), tag.getType());
```

## Formato de Mensajes

### Formato de Consola (Desarrollo)

```
2024-01-15 10:30:00.123 DEBUG [main] c.d.d.a.u.c.ManageCustomersUseCaseImpl - [abc123] [] Creating customer [name=Acme, identification=RUT-123]
```

### Formato de Archivo

```
2024-01-15 10:30:00.123 DEBUG [main] com.dunewave.dossier.application.usecase.customer.ManageCustomersUseCaseImpl - [correlationId=abc123] [userId=1] [customerId=] Creating customer [name=Acme, identification=RUT-123]
```

### Formato JSON (Produccion)

```json
{
  "timestamp": "2024-01-15 10:30:00.123",
  "level": "DEBUG",
  "thread": "main",
  "logger": "com.dunewave.dossier.application.usecase.customer.ManageCustomersUseCaseImpl",
  "correlationId": "abc123",
  "userId": "1",
  "customerId": "",
  "message": "Creating customer [name=Acme, identification=RUT-123]"
}
```

## MDC (Mapped Diagnostic Context)

### Variables de Contexto

| Variable | Descripcion | Origen |
|----------|-------------|--------|
| `correlationId` | ID unico por request | Header `X-Correlation-Id` o generado |
| `userId` | ID del usuario actual | Header `X-User-Id` o contexto de seguridad |
| `customerId` | ID del cliente en contexto | Extraido de la ruta o header |
| `requestMethod` | Metodo HTTP | Request |
| `requestUri` | URI de la solicitud | Request |

### LoggingFilter

El `LoggingFilter` automaticamente:
1. Genera o extrae el `correlationId`
2. Extrae contexto del usuario
3. Agrega el `correlationId` al header de respuesta
4. Limpia el MDC al finalizar

### Uso Manual del MDC

```java
import com.dunewave.dossier.infrastructure.config.LoggingFilter;

// Establecer customerId en codigo
LoggingFilter.setCustomerId(customerId);

// Obtener correlationId actual
String correlationId = LoggingFilter.getCorrelationId();
```

## Archivos de Log

### Ubicacion

Por defecto en `./logs/`:

```
logs/
├── dossier-back-hexagonal.log       # Log general
├── dossier-back-hexagonal-error.log # Solo errores
└── dossier-back-hexagonal-json.log  # Formato JSON (produccion)
```

### Rotacion de Archivos

- **Rotacion:** Diaria
- **Retencion:** 30 dias
- **Tamano maximo total:** 3GB (general), 1GB (errores)

### Nombre de Archivos Rotados

```
dossier-back-hexagonal.2024-01-15.log
dossier-back-hexagonal-error.2024-01-15.log
```

## Configuracion por Perfil

### Desarrollo (dev)

```xml
<springProfile name="dev">
    <logger name="com.dunewave.dossier" level="DEBUG"/>
    <logger name="org.hibernate.SQL" level="DEBUG"/>
    <logger name="org.springframework.web" level="DEBUG"/>
</springProfile>
```

### Produccion (prod)

```xml
<springProfile name="prod">
    <logger name="com.dunewave.dossier" level="INFO"/>
    <logger name="org.hibernate.SQL" level="WARN"/>
    <logger name="org.springframework" level="WARN"/>
</springProfile>
```

## Patrones de Logging por Capa

### Controllers

```java
log.debug("POST /customers - Creating customer [name={}, identification={}]", ...);
log.info("POST /customers - Customer created [id={}]", result.id());
```

### Use Cases

```java
log.info("Creating customer [name={}, identification={}]", ...);
log.info("Customer created successfully [id={}, name={}]", ...);
log.warn("Customer creation failed - duplicate identification [identification={}]", ...);
```

### Repository Adapters

```java
log.debug("Saving customer to database [id={}]", customer.getId());
log.debug("Customer saved [id={}, generatedId={}]", ...);
```

### Domain Services

```java
log.debug("Building payload [tagsCount={}, customizationsCount={}]", ...);
log.trace("Processing tag [tag={}, type={}]", ...);
```

## Troubleshooting con Logs

### Encontrar una Request Especifica

```bash
grep "correlationId=abc123" logs/dossier-back-hexagonal.log
```

### Ver Errores Recientes

```bash
tail -100 logs/dossier-back-hexagonal-error.log
```

### Filtrar por Clase

```bash
grep "ManageCustomersUseCaseImpl" logs/dossier-back-hexagonal.log
```

### Contar Errores por Tipo

```bash
grep "ERROR" logs/dossier-back-hexagonal.log | cut -d'-' -f6 | sort | uniq -c | sort -rn
```

## Metricas de Rendimiento en Logs

Los logs incluyen tiempos de ejecucion para operaciones criticas:

```
Document processing completed [processId=1, resultKey=..., outputSize=105000 bytes, totalDuration=2340ms]
File uploaded to S3 [bucket=dossier, key=..., size=105000 bytes, duration=450ms]
NATS request completed [subject=dossier.tags.resolve.text, responseSize=150 bytes, duration=25ms]
```

## Mejores Practicas

1. **Siempre incluir contexto relevante:**
   ```java
   log.info("Creating process [customerId={}, templateId={}, userId={}]", ...);
   ```

2. **Usar placeholders, no concatenacion:**
   ```java
   // Correcto
   log.debug("Finding by id [id={}]", id);

   // Incorrecto
   log.debug("Finding by id [id=" + id + "]");
   ```

3. **Incluir excepcion completa en ERROR:**
   ```java
   log.error("Processing failed [id={}]", id, exception);
   ```

4. **No loguear informacion sensible:**
   ```java
   // Incorrecto
   log.debug("User login [username={}, password={}]", username, password);

   // Correcto
   log.debug("User login [username={}]", username);
   ```
