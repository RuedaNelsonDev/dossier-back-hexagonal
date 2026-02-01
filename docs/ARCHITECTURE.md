# Arquitectura Hexagonal

Este proyecto implementa la Arquitectura Hexagonal (Ports and Adapters), propuesta por Alistair Cockburn, que permite aislar la logica de negocio de los detalles tecnicos de infraestructura.

## Diagrama de Capas

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         INFRASTRUCTURE LAYER                             │
│  ┌─────────────────────┐                    ┌─────────────────────────┐ │
│  │   REST Controllers  │                    │   JPA Repositories      │ │
│  │   (Input Adapters)  │                    │   S3 Storage            │ │
│  │   Worker            │                    │   NATS Client           │ │
│  └─────────┬───────────┘                    │   (Output Adapters)     │ │
│            │                                 └───────────┬─────────────┘ │
└────────────│─────────────────────────────────────────────│───────────────┘
             │                                             │
             ▼                                             ▲
┌─────────────────────────────────────────────────────────────────────────┐
│                         APPLICATION LAYER                                │
│  ┌─────────────────────┐                    ┌─────────────────────────┐ │
│  │   Input Ports       │◄──────────────────►│   Use Cases             │ │
│  │   (Interfaces)      │                    │   (Implementations)     │ │
│  └─────────────────────┘                    └───────────┬─────────────┘ │
│                                                          │               │
│  ┌─────────────────────────────────────────────────────┐│               │
│  │   DTOs (Commands, Results)    Mappers               ││               │
│  └─────────────────────────────────────────────────────┘│               │
└──────────────────────────────────────────────────────────│───────────────┘
                                                           │
                                                           ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                           DOMAIN LAYER                                   │
│  ┌─────────────────────┐ ┌─────────────────┐ ┌────────────────────────┐ │
│  │   Domain Models     │ │ Domain Services │ │    Output Ports        │ │
│  │   - Customer        │ │ - PayloadBuilder│ │    (Interfaces)        │ │
│  │   - Template        │ │ - ProcessState  │ │ - CustomerRepository   │ │
│  │   - DocumentTag     │ │ - TagResolution │ │ - TemplateRepository   │ │
│  │   - DocumentProcess │ └─────────────────┘ │ - FileStoragePort      │ │
│  │   - ProcessedFile   │                     │ - TagResolverPort      │ │
│  └─────────────────────┘ ┌─────────────────┐ └────────────────────────┘ │
│                          │ Domain Exceptions│                            │
│                          └─────────────────┘                            │
└─────────────────────────────────────────────────────────────────────────┘
```

## Flujo de Dependencias

```
Infrastructure ──► Application ──► Domain
      │                 │              ▲
      │                 └──────────────┘
      └────────────────────────────────┘
```

Las dependencias siempre apuntan hacia el centro (Domain). Esto se logra mediante la inversion de dependencias usando interfaces (Ports).

## Descripcion de Capas

### Domain Layer (Nucleo)

El corazon de la aplicacion. Contiene la logica de negocio pura sin dependencias externas.

**Ubicacion:** `com.dunewave.dossier.domain`

#### Componentes:

**Models** (`domain/model/`)
- Entidades de negocio (Customer, Template, DocumentTag, etc.)
- Value Objects (AuditInfo, StorageLocation, PageRequest)
- Enums (ProcessStatus, TagType)

**Domain Services** (`domain/service/`)
- `PayloadBuilderService`: Construye el payload para procesamiento
- `ProcessStateService`: Gestiona transiciones de estado de procesos
- `TagResolutionService`: Logica de resolucion de tags

**Output Ports** (`domain/port/out/`)
- Interfaces que definen las operaciones de persistencia
- Interfaces para almacenamiento de archivos
- Interfaces para mensajeria

**Exceptions** (`domain/exception/`)
- `DomainException`: Excepcion base
- `EntityNotFoundException`: Entidad no encontrada
- `DuplicateEntityException`: Entidad duplicada
- `InvalidOperationException`: Operacion invalida
- `ProcessingException`: Error de procesamiento

### Application Layer

Orquesta los casos de uso conectando el dominio con el mundo exterior.

**Ubicacion:** `com.dunewave.dossier.application`

#### Componentes:

**Input Ports** (`application/port/in/`)
- Interfaces que definen los casos de uso
- `ManageCustomersUseCase`
- `ManageTemplatesUseCase`
- `ManageTagsUseCase`
- `CreateDocumentProcessUseCase`
- `ProcessDocumentUseCase`
- `DownloadDocumentUseCase`

**Use Cases** (`application/usecase/`)
- Implementaciones de los casos de uso
- Orquestan llamadas a repositorios y servicios de dominio
- Manejan transacciones

**DTOs** (`application/dto/`)
- **Commands**: Datos de entrada (CreateCustomerCommand, etc.)
- **Results**: Datos de salida (CustomerResult, ProcessResult, etc.)

**Mappers** (`application/mapper/`)
- Conversion entre modelos de dominio y DTOs

### Infrastructure Layer

Implementaciones concretas de adaptadores y configuracion.

**Ubicacion:** `com.dunewave.dossier.infrastructure`

#### Componentes:

**Input Adapters** (`adapter/in/`)
- **REST Controllers**: Exponen la API HTTP
- **Workers**: Procesan documentos de la cola

**Output Adapters** (`adapter/out/`)
- **Persistence Adapters**: Implementan repositorios usando JPA
- **Storage Adapters**: S3 y almacenamiento local
- **Messaging Adapters**: Cliente NATS

**Configuration** (`config/`)
- Configuracion de Spring (beans, CORS, etc.)
- Properties classes para configuracion tipada

## Principios de Diseno

### 1. Inversion de Dependencias (DIP)
El dominio define interfaces (ports) que son implementadas por la infraestructura.

```java
// Domain Port (Interface)
public interface CustomerRepository {
    Customer save(Customer customer);
    Optional<Customer> findById(Long id);
}

// Infrastructure Adapter (Implementation)
@Component
public class CustomerRepositoryAdapter implements CustomerRepository {
    private final CustomerJpaRepository jpaRepository;
    // ...
}
```

### 2. Separacion de Concerns
Cada capa tiene una responsabilidad clara:
- Domain: Logica de negocio
- Application: Orquestacion de casos de uso
- Infrastructure: Detalles tecnicos

### 3. Testabilidad
La separacion permite:
- Tests unitarios del dominio sin frameworks
- Tests de integracion por capa
- Mocks faciles de crear

### 4. Independencia de Framework
El nucleo de la aplicacion no depende de Spring ni de ninguna tecnologia especifica.

## Flujo de una Operacion Tipica

### Ejemplo: Crear un Cliente

1. **REST Controller** recibe la peticion HTTP
2. Mapea el request a un **Command**
3. Llama al **Use Case** (Input Port)
4. El Use Case:
   - Valida reglas de negocio
   - Crea la entidad de **Domain**
   - Llama al **Repository** (Output Port)
5. El **Repository Adapter** persiste usando JPA
6. El Use Case retorna un **Result**
7. El Controller retorna la respuesta HTTP

```
HTTP Request
    │
    ▼
┌───────────────────┐
│ CustomerController │
└─────────┬─────────┘
          │ CreateCustomerCommand
          ▼
┌─────────────────────────────┐
│ ManageCustomersUseCaseImpl  │
└─────────────┬───────────────┘
              │ Customer (domain)
              ▼
┌─────────────────────────────┐
│ CustomerRepositoryAdapter   │
└─────────────┬───────────────┘
              │
              ▼
        ┌──────────┐
        │ Database │
        └──────────┘
```

## Estructura de Paquetes

```
com.dunewave.dossier/
├── DossierApplication.java          # Main class
├── application/
│   ├── dto/
│   │   ├── command/                 # Input DTOs
│   │   └── result/                  # Output DTOs
│   ├── mapper/                      # Domain <-> DTO mappers
│   ├── port/
│   │   └── in/                      # Use case interfaces
│   │       ├── customer/
│   │       ├── document/
│   │       └── process/
│   └── usecase/                     # Use case implementations
│       ├── customer/
│       ├── document/
│       └── process/
├── domain/
│   ├── exception/                   # Domain exceptions
│   ├── model/                       # Domain entities
│   │   ├── common/
│   │   ├── customer/
│   │   ├── document/
│   │   ├── process/
│   │   └── user/
│   ├── port/
│   │   └── out/                     # Output port interfaces
│   │       ├── config/
│   │       ├── document/
│   │       ├── messaging/
│   │       ├── persistence/
│   │       └── storage/
│   └── service/                     # Domain services
└── infrastructure/
    ├── adapter/
    │   ├── in/                      # Input adapters
    │   │   ├── dto/
    │   │   ├── rest/
    │   │   └── worker/
    │   └── out/                     # Output adapters
    │       ├── config/
    │       ├── document/
    │       ├── messaging/
    │       ├── persistence/
    │       └── storage/
    └── config/                      # Spring configuration
        └── properties/
```
