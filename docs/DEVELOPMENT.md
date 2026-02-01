# Guia para Desarrolladores

## Setup del Entorno de Desarrollo

### Requisitos

- JDK 21
- Gradle 8.11+ (o usar wrapper)
- IDE (IntelliJ IDEA recomendado)
- Docker (para SQL Server local)
- Git

### Clonar Repositorio

```bash
git clone <repository-url>
cd dossier-back-hexagonal
```

### Configurar Base de Datos Local

```bash
# Iniciar SQL Server en Docker
docker run -e "ACCEPT_EULA=Y" \
           -e "SA_PASSWORD=YourStrong@Password" \
           -p 1433:1433 \
           --name sqlserver \
           -d mcr.microsoft.com/mssql/server:2022-latest

# Crear base de datos
docker exec -it sqlserver /opt/mssql-tools18/bin/sqlcmd \
  -S localhost -U SA -P "YourStrong@Password" \
  -Q "CREATE DATABASE dossier_db" -C
```

### Configurar application-dev.yml

Actualizar credenciales en `src/main/resources/application-dev.yml`:

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:1433;databaseName=dossier_db;encrypt=true;trustServerCertificate=true
    username: sa
    password: "YourStrong@Password"
```

### Ejecutar Aplicacion

```bash
./gradlew bootRun
```

La aplicacion estara disponible en `http://localhost:8080/api`

## Estructura de Paquetes

```
src/main/java/com/dunewave/dossier/
├── application/           # Capa de aplicacion
│   ├── dto/              # Data Transfer Objects
│   │   ├── command/      # Objetos de entrada
│   │   └── result/       # Objetos de salida
│   ├── mapper/           # Mappers entre capas
│   ├── port/in/          # Interfaces de casos de uso
│   └── usecase/          # Implementaciones
├── domain/               # Capa de dominio (nucleo)
│   ├── exception/        # Excepciones de negocio
│   ├── model/            # Entidades y value objects
│   ├── port/out/         # Interfaces de salida
│   └── service/          # Servicios de dominio
└── infrastructure/       # Capa de infraestructura
    ├── adapter/
    │   ├── in/           # Adaptadores de entrada
    │   │   ├── rest/     # Controllers
    │   │   └── worker/   # Procesadores
    │   └── out/          # Adaptadores de salida
    │       ├── persistence/
    │       ├── storage/
    │       └── messaging/
    └── config/           # Configuracion Spring
```

## Convenciones de Codigo

### Nombres

| Tipo | Convencion | Ejemplo |
|------|------------|---------|
| Clases | PascalCase | `CustomerController` |
| Interfaces | PascalCase | `CustomerRepository` |
| Metodos | camelCase | `findById()` |
| Variables | camelCase | `customerId` |
| Constantes | UPPER_SNAKE | `MAX_RETRY_COUNT` |
| Paquetes | lowercase | `com.dunewave.dossier` |

### Estructura de Clases

```java
@Slf4j
@Service
@Transactional
public class ManageCustomersUseCaseImpl implements ManageCustomersUseCase {

    // 1. Constantes
    private static final int MAX_NAME_LENGTH = 255;

    // 2. Dependencias (final)
    private final CustomerRepository customerRepository;

    // 3. Constructor (inyeccion de dependencias)
    public ManageCustomersUseCaseImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // 4. Metodos publicos (del interface)
    @Override
    public CustomerResult create(CreateCustomerCommand command) {
        log.info("Creating customer [name={}]", command.name());
        // ...
    }

    // 5. Metodos privados
    private CustomerResult toResult(Customer customer) {
        // ...
    }
}
```

### Logging

```java
// INFO para operaciones de negocio
log.info("Customer created successfully [id={}, name={}]", id, name);

// DEBUG para detalles de ejecucion
log.debug("Finding customer by id [id={}]", id);

// WARN para situaciones no criticas
log.warn("Customer not found [id={}]", id);

// ERROR para errores (incluir excepcion)
log.error("Failed to process [id={}]", id, exception);
```

## Como Agregar Nuevas Funcionalidades

### 1. Crear Modelo de Dominio

```java
// domain/model/example/Example.java
@Getter
@Setter
public class Example {
    private Long id;
    private String name;
    private AuditInfo audit;

    public static Example create(String name, String createdBy) {
        Example example = new Example();
        example.setName(name);
        example.setAudit(AuditInfo.create(createdBy));
        return example;
    }

    public void validate() {
        if (name == null || name.isBlank()) {
            throw new InvalidOperationException("Name is required");
        }
    }
}
```

### 2. Crear Puerto de Salida

```java
// domain/port/out/persistence/ExampleRepository.java
public interface ExampleRepository {
    Example save(Example example);
    Optional<Example> findById(Long id);
    List<Example> findAll();
    void delete(Example example);
}
```

### 3. Crear DTOs

```java
// application/dto/command/CreateExampleCommand.java
public record CreateExampleCommand(
    String name,
    String createdBy
) {}

// application/dto/result/ExampleResult.java
public record ExampleResult(
    Long id,
    String name,
    LocalDateTime createdAt
) {}
```

### 4. Crear Puerto de Entrada (Caso de Uso)

```java
// application/port/in/example/ManageExamplesUseCase.java
public interface ManageExamplesUseCase {
    ExampleResult create(CreateExampleCommand command);
    ExampleResult findById(Long id);
    List<ExampleResult> findAll();
    void delete(Long id);
}
```

### 5. Implementar Caso de Uso

```java
// application/usecase/example/ManageExamplesUseCaseImpl.java
@Slf4j
@Service
@Transactional
public class ManageExamplesUseCaseImpl implements ManageExamplesUseCase {

    private final ExampleRepository exampleRepository;

    public ManageExamplesUseCaseImpl(ExampleRepository exampleRepository) {
        this.exampleRepository = exampleRepository;
    }

    @Override
    public ExampleResult create(CreateExampleCommand command) {
        log.info("Creating example [name={}]", command.name());

        Example example = Example.create(command.name(), command.createdBy());
        example.validate();
        Example saved = exampleRepository.save(example);

        log.info("Example created [id={}, name={}]", saved.getId(), saved.getName());
        return toResult(saved);
    }

    private ExampleResult toResult(Example example) {
        return new ExampleResult(
            example.getId(),
            example.getName(),
            example.getAudit().createdAt()
        );
    }
}
```

### 6. Crear Entidad JPA

```java
// infrastructure/adapter/out/persistence/entity/ExampleJpaEntity.java
@Entity
@Table(name = "examples")
@Getter
@Setter
public class ExampleJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
```

### 7. Crear Repository JPA

```java
// infrastructure/adapter/out/persistence/repository/ExampleJpaRepository.java
public interface ExampleJpaRepository extends JpaRepository<ExampleJpaEntity, Long> {
}
```

### 8. Implementar Adaptador de Repositorio

```java
// infrastructure/adapter/out/persistence/adapter/ExampleRepositoryAdapter.java
@Slf4j
@Component
public class ExampleRepositoryAdapter implements ExampleRepository {

    private final ExampleJpaRepository jpaRepository;
    private final JpaEntityMapper mapper;

    // ... implementar metodos
}
```

### 9. Crear Controller

```java
// infrastructure/adapter/in/rest/ExampleController.java
@Slf4j
@RestController
@RequestMapping("/examples")
public class ExampleController {

    private final ManageExamplesUseCase manageExamplesUseCase;

    public ExampleController(ManageExamplesUseCase manageExamplesUseCase) {
        this.manageExamplesUseCase = manageExamplesUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExampleResult>> create(
            @Valid @RequestBody CreateExampleRequest request) {
        log.debug("POST /examples - Creating example [name={}]", request.name());

        CreateExampleCommand command = new CreateExampleCommand(
            request.name(),
            "system"
        );

        ExampleResult result = manageExamplesUseCase.create(command);
        log.info("POST /examples - Example created [id={}]", result.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }
}
```

## Testing

### Ejecutar Tests

```bash
# Todos los tests
./gradlew test

# Tests especificos
./gradlew test --tests "ManageCustomersUseCaseImplTest"
```

### Estructura de Tests

```
src/test/java/com/dunewave/dossier/
├── application/
│   └── usecase/
│       └── customer/
│           └── ManageCustomersUseCaseImplTest.java
├── domain/
│   └── model/
│       └── CustomerTest.java
└── infrastructure/
    └── adapter/
        └── in/
            └── rest/
                └── CustomerControllerTest.java
```

## Git Workflow

### Branches

- `main` - Produccion estable
- `develop` - Desarrollo
- `feature/*` - Nuevas funcionalidades
- `bugfix/*` - Correcciones
- `hotfix/*` - Correcciones urgentes en produccion

### Commits

```bash
# Formato
<tipo>: <descripcion>

# Tipos
feat: Nueva funcionalidad
fix: Correccion de bug
docs: Documentacion
refactor: Refactorizacion
test: Tests
chore: Tareas de mantenimiento

# Ejemplos
feat: add customer creation endpoint
fix: handle duplicate identification error
docs: update API documentation
```

### Pull Requests

1. Crear branch desde `develop`
2. Implementar cambios
3. Ejecutar tests localmente
4. Crear PR hacia `develop`
5. Esperar revision de codigo
6. Merge despues de aprobacion

## Herramientas Utiles

### IntelliJ IDEA Plugins

- Lombok
- Spring Boot Assistant
- SonarLint

### Comandos Gradle Utiles

```bash
# Compilar
./gradlew build

# Ejecutar
./gradlew bootRun

# Tests
./gradlew test

# Limpiar
./gradlew clean

# Ver dependencias
./gradlew dependencies
```
