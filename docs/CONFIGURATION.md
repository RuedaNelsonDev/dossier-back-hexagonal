# Guia de Configuracion

## Archivos de Configuracion

El proyecto utiliza YAML para la configuracion con soporte para perfiles de Spring:

- `application.yml` - Configuracion base
- `application-dev.yml` - Configuracion de desarrollo
- `application-prod.yml` - Configuracion de produccion

## Propiedades de Aplicacion

### Configuracion Base (application.yml)

```yaml
spring:
  application:
    name: dossier-back-hexagonal
  profiles:
    active: dev  # Perfil activo por defecto

  datasource:
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.SQLServerDialect
        format_sql: true

server:
  port: 8080
  servlet:
    context-path: /api

# Configuracion personalizada
app:
  storage:
    default-location: S3
    local:
      base-path: ./storage
    s3:
      bucket-name: ${AWS_S3_BUCKET:dossier-bucket}
      region: ${AWS_REGION:us-east-1}
      presigned-url-expiration-minutes: 60

  nats:
    server-url: ${NATS_URL:nats://localhost:4222}
    connection-timeout-seconds: 10
    request-timeout-seconds: 30

  processor:
    worker-enabled: true
    poll-interval-seconds: 5
    max-concurrent-processes: 3
```

### Perfil de Desarrollo (application-dev.yml)

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:63691;databaseName=dossier_db;encrypt=true;trustServerCertificate=true
    username: sa
    password: "your-password"

  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update

logging:
  level:
    com.dunewave.dossier: DEBUG
    org.springframework.web: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE

app:
  storage:
    default-location: LOCAL
    local:
      base-path: ./storage/dev
```

### Perfil de Produccion (application-prod.yml)

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

  jpa:
    show-sql: false
    hibernate:
      ddl-auto: validate

logging:
  level:
    com.dunewave.dossier: INFO
    org.springframework.web: WARN

app:
  storage:
    default-location: S3
```

## Variables de Entorno

### Requeridas en Produccion

| Variable | Descripcion | Ejemplo |
|----------|-------------|---------|
| `DB_URL` | URL de conexion a SQL Server | `jdbc:sqlserver://host:1433;databaseName=dossier` |
| `DB_USERNAME` | Usuario de base de datos | `dossier_user` |
| `DB_PASSWORD` | Contrasena de base de datos | `secure_password` |
| `AWS_S3_BUCKET` | Nombre del bucket S3 | `my-dossier-bucket` |
| `AWS_REGION` | Region de AWS | `us-east-1` |
| `NATS_URL` | URL del servidor NATS | `nats://nats-server:4222` |

### Opcionales

| Variable | Descripcion | Default |
|----------|-------------|---------|
| `LOG_PATH` | Directorio de logs | `./logs` |
| `SPRING_PROFILES_ACTIVE` | Perfil activo | `dev` |

## Configuracion de Base de Datos

### SQL Server

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:1433;databaseName=dossier_db;encrypt=true;trustServerCertificate=true
    username: sa
    password: your-password
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.SQLServerDialect
```

**Crear base de datos SQL Server:**
```bash
# Ejecutar script de creacion
sqlcmd -S localhost -U sa -P "YourPassword" -i scripts/create_database_sqlserver.sql

# O desde Docker
docker exec -it sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "YourPassword" -i /scripts/create_database_sqlserver.sql -C
```

**Nota:** El script usa `NVARCHAR` para soporte completo de Unicode (árabe, chino, etc.).

### PostgreSQL

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/dossier_db?useUnicode=true&characterEncoding=UTF-8
    username: dossier_app
    password: your-password
    driver-class-name: org.postgresql.Driver
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

**Crear base de datos PostgreSQL:**
```bash
# Ejecutar script de creacion
psql -U postgres -c "CREATE DATABASE dossier_db WITH ENCODING='UTF8';"
psql -U postgres -d dossier_db -f scripts/create_database_postgresql.sql
```

**Dependencia Gradle para PostgreSQL:**
```groovy
runtimeOnly 'org.postgresql:postgresql'
```

### Opciones de JPA/Hibernate

| Propiedad | Descripcion | Valores |
|-----------|-------------|---------|
| `ddl-auto` | Estrategia DDL | `none`, `validate`, `update`, `create`, `create-drop` |
| `show-sql` | Mostrar SQL en consola | `true`, `false` |
| `format_sql` | Formatear SQL | `true`, `false` |

**Recomendaciones:**
- **Desarrollo:** `ddl-auto: update`
- **Produccion:** `ddl-auto: validate`

## Configuracion de AWS S3

### Credenciales AWS

La aplicacion usa el AWS SDK que busca credenciales en este orden:
1. Variables de entorno (`AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`)
2. Archivo de credenciales (`~/.aws/credentials`)
3. IAM Role (para EC2/ECS)

### Propiedades S3

```yaml
app:
  storage:
    default-location: S3
    s3:
      bucket-name: my-bucket
      region: us-east-1
      presigned-url-expiration-minutes: 60
```

## Configuracion de NATS

```yaml
app:
  nats:
    server-url: nats://localhost:4222
    connection-timeout-seconds: 10
    request-timeout-seconds: 30
```

**Notas:**
- Si NATS no esta disponible, la aplicacion inicia sin soporte de resolucion dinamica de tags
- Los tags SQL, IMAGE y PDF requieren NATS para ser resueltos

## Configuracion del Worker

```yaml
app:
  processor:
    worker-enabled: true
    poll-interval-seconds: 5
    max-concurrent-processes: 3
```

| Propiedad | Descripcion | Default |
|-----------|-------------|---------|
| `worker-enabled` | Habilitar procesamiento de documentos | `true` |
| `poll-interval-seconds` | Intervalo de polling en segundos | `5` |
| `max-concurrent-processes` | Procesos concurrentes maximos | `3` |

## Configuracion de Internacionalizacion (i18n)

La aplicacion soporta multiples idiomas con espanol como idioma por defecto.

### Idiomas Soportados

| Codigo | Idioma |
|--------|--------|
| `es` | Espanol (por defecto) |
| `en` | Ingles |

### Archivos de Mensajes

```
src/main/resources/i18n/
├── messages.properties        # Mensajes por defecto (espanol)
├── messages_es.properties     # Mensajes en espanol
└── messages_en.properties     # Mensajes en ingles
```

### Como Cambiar el Idioma

#### Via Header Accept-Language

```bash
curl -H "Accept-Language: en" http://localhost:8080/api/customers
```

#### Via Parametro de Query

```bash
curl http://localhost:8080/api/customers?lang=en
```

### Orden de Prioridad

1. Parametro de query `?lang=xx`
2. Header `Accept-Language`
3. Espanol por defecto

### Usar Mensajes en Codigo

```java
@Autowired
private MessageService messageService;

// Mensaje simple
String msg = messageService.getMessage("customer.created");

// Mensaje con parametros
String msg = messageService.getMessage("customer.not.found", customerId);

// Metodos de conveniencia
String msg = messageService.customerNotFound(customerId);
```

### Agregar Nuevos Mensajes

1. Agregar la clave en `messages.properties` (espanol)
2. Agregar la traduccion en `messages_en.properties` (ingles)
3. Opcionalmente agregar en `messages_es.properties`

```properties
# messages.properties
mi.nuevo.mensaje=Este es un mensaje nuevo con parametro {0}

# messages_en.properties
mi.nuevo.mensaje=This is a new message with parameter {0}
```

## Configuracion de Logging

Ver [LOGGING.md](LOGGING.md) para configuracion detallada del sistema de logging.

### Niveles Rapidos

```yaml
logging:
  level:
    root: INFO
    com.dunewave.dossier: DEBUG
    org.springframework: WARN
    org.hibernate: WARN
```

## Activar Perfil

### Via Linea de Comandos

```bash
java -jar app.jar --spring.profiles.active=prod
```

### Via Variable de Entorno

```bash
export SPRING_PROFILES_ACTIVE=prod
java -jar app.jar
```

### Via Gradle

```bash
./gradlew bootRun --args='--spring.profiles.active=prod'
```

## Ejemplo Completo de Produccion

```bash
export DB_URL="jdbc:sqlserver://prod-db:1433;databaseName=dossier;encrypt=true"
export DB_USERNAME="dossier_app"
export DB_PASSWORD="secure_password_123"
export AWS_S3_BUCKET="dossier-prod-bucket"
export AWS_REGION="us-east-1"
export NATS_URL="nats://nats-cluster:4222"
export LOG_PATH="/var/log/dossier"
export SPRING_PROFILES_ACTIVE="prod"

java -jar dossier-back-hexagonal-1.0.0.jar
```
