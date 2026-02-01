# Dossier Back-End - Hexagonal Architecture

Sistema de procesamiento de documentos Word con arquitectura hexagonal, diseñado para reemplazar placeholders en plantillas con datos dinámicos.

## Tecnologias

- **Java 21** - Runtime
- **Spring Boot 3.5.7** - Framework principal
- **Spring Data JPA** - Persistencia
- **Microsoft SQL Server** - Base de datos
- **AWS S3** - Almacenamiento de archivos
- **NATS** - Mensajeria para resolucion de tags
- **Apache POI** - Procesamiento de documentos Word
- **PDFBox** - Procesamiento de PDFs
- **Gradle 8.11** - Build tool
- **Lombok** - Reduccion de boilerplate
- **i18n** - Soporte multilenguaje (Espanol/Ingles)

## Requisitos Previos

- JDK 21 o superior
- SQL Server (local o remoto)
- AWS Account (para S3)
- NATS Server (opcional, para resolucion dinamica de tags)

## Instalacion

1. Clonar el repositorio:
```bash
git clone <repository-url>
cd dossier-back-hexagonal
```

2. Configurar la base de datos en `src/main/resources/application-dev.yml`

3. Ejecutar la aplicacion:
```bash
./gradlew bootRun
```

## Como Ejecutar

### Desarrollo
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### Produccion
```bash
./gradlew build
java -jar build/libs/dossier-back-hexagonal-1.0.0.jar --spring.profiles.active=prod
```

### Tests
```bash
./gradlew test
```

## Estructura del Proyecto

```
src/main/java/com/dunewave/dossier/
├── application/           # Casos de uso y DTOs
│   ├── dto/              # Comandos y resultados
│   ├── mapper/           # Mappers entre capas
│   ├── port/in/          # Puertos de entrada (interfaces de casos de uso)
│   └── usecase/          # Implementaciones de casos de uso
├── domain/               # Logica de negocio pura
│   ├── exception/        # Excepciones de dominio
│   ├── model/            # Entidades y value objects
│   ├── port/out/         # Puertos de salida (interfaces de repositorios)
│   └── service/          # Servicios de dominio
└── infrastructure/       # Adaptadores e implementaciones
    ├── adapter/in/       # Adaptadores de entrada (REST, Workers)
    ├── adapter/out/      # Adaptadores de salida (DB, S3, NATS)
    └── config/           # Configuracion de Spring
```

## Internacionalizacion (i18n)

La API soporta multiples idiomas:
- **Espanol (es)** - Idioma por defecto
- **Ingles (en)**

Para cambiar el idioma, usar el header `Accept-Language` o el parametro `?lang=`:

```bash
# Via header
curl -H "Accept-Language: en" http://localhost:8080/api/customers

# Via parametro
curl http://localhost:8080/api/customers?lang=en
```

## API Endpoints

El servidor corre en `http://localhost:8080/api`

### Documentacion Interactiva (Swagger)

- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api/v3/api-docs
- **OpenAPI YAML**: http://localhost:8080/api/v3/api-docs.yaml

### Principales recursos:
- `/customers` - Gestion de clientes
- `/tags` - Gestion de tags de documentos
- `/tag-customizations` - Personalizaciones de tags por plantilla
- `/templates` - Gestion de plantillas Word
- `/processes` - Procesamiento de documentos
- `/processed-files` - Archivos procesados

Ver [API.md](docs/API.md) para documentacion completa.

## Documentacion Adicional

- [ARCHITECTURE.md](docs/ARCHITECTURE.md) - Arquitectura hexagonal detallada
- [API.md](docs/API.md) - Documentacion completa de endpoints
- [CONFIGURATION.md](docs/CONFIGURATION.md) - Guia de configuracion
- [LOGGING.md](docs/LOGGING.md) - Sistema de logging
- [DATABASE.md](docs/DATABASE.md) - Esquema de base de datos
- [DEPLOYMENT.md](docs/DEPLOYMENT.md) - Guia de despliegue
- [DEVELOPMENT.md](docs/DEVELOPMENT.md) - Guia para desarrolladores

## Licencia

Propietario - Dunewave
