# Esquema de Base de Datos

## Bases de Datos Soportadas

| Base de Datos | Script | Notas |
|---------------|--------|-------|
| SQL Server | `scripts/create_database_sqlserver.sql` | NVARCHAR para Unicode |
| PostgreSQL | `scripts/create_database_postgresql.sql` | UTF-8 nativo |

### Ejecutar Scripts

**SQL Server:**
```bash
sqlcmd -S localhost -U sa -P "YourPassword" -i scripts/create_database_sqlserver.sql
```

**PostgreSQL:**
```bash
psql -U postgres -f scripts/create_database_postgresql.sql
```

## Soporte Multilenguaje (UTF-8)

La base de datos soporta caracteres de cualquier idioma:
- **Español, Inglés, Francés, Alemán, Portugués**
- **Árabe (العربية), Hebreo (עברית)**
- **Chino (中文), Japonés (日本語), Coreano (한국어)**
- **Ruso (Русский), Griego (Ελληνικά)**

### SQL Server
Usar `NVARCHAR` para columnas con texto multilenguaje (ya configurado en entidades JPA).

### PostgreSQL
`VARCHAR` y `TEXT` soportan UTF-8 de forma nativa. Asegurar que la base de datos se cree con:
```sql
CREATE DATABASE dossier_db
    WITH ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.UTF-8'
    LC_CTYPE = 'en_US.UTF-8';
```

## Diagrama ER

```
┌─────────────────┐       ┌─────────────────┐
│    customers    │       │      users      │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ name            │       │ username        │
│ identification  │       │ email           │
│ active          │       │ role_id (FK)    │
│ created_at      │       │ active          │
│ created_by      │       │ created_at      │
│ updated_at      │       └────────┬────────┘
│ updated_by      │                │
└────────┬────────┘                │
         │                         │
         │                         │
    ┌────┴────┐                    │
    │         │                    │
    ▼         ▼                    │
┌─────────────────┐  ┌─────────────────┐
│  document_tags  │  │   templates     │
├─────────────────┤  ├─────────────────┤
│ id (PK)         │  │ id (PK)         │
│ customer_id(FK) │  │ customer_id(FK) │
│ type_id         │  │ name            │
│ tag             │  │ description     │
│ value           │  │ file_name       │
│ default_value   │  │ file_size       │
│ description     │  │ s3_key          │
│ active          │  │ storage_location│
│ created_at      │  │ active          │
│ created_by      │  │ created_at      │
│ updated_at      │  │ updated_at      │
│ updated_by      │  └────────┬────────┘
└────────┬────────┘           │
         │                    │
         │     ┌──────────────┘
         │     │
         ▼     ▼
┌───────────────────────────┐
│   tag_customizations      │
├───────────────────────────┤
│ id (PK)                   │
│ template_id (FK)          │
│ tag_id (FK)               │
│ custom_value              │
│ sort_order                │
│ active                    │
│ created_at                │
│ updated_at                │
└───────────────────────────┘

┌─────────────────┐       ┌─────────────────┐
│   templates     │       │      users      │
└────────┬────────┘       └────────┬────────┘
         │                         │
         └───────────┬─────────────┘
                     │
                     ▼
         ┌─────────────────────────┐
         │   document_processes    │
         ├─────────────────────────┤
         │ id (PK)                 │
         │ customer_id (FK)        │
         │ template_id (FK)        │
         │ user_id (FK)            │
         │ status                  │
         │ payload (JSON)          │
         │ result_storage_key      │
         │ result_storage_location │
         │ error_message           │
         │ created_at              │
         │ started_at              │
         │ processed_at            │
         │ processing_time_ms      │
         └───────────┬─────────────┘
                     │
                     ▼
         ┌─────────────────────────┐
         │    processed_files      │
         ├─────────────────────────┤
         │ id (PK)                 │
         │ process_id (FK)         │
         │ file_name               │
         │ file_type               │
         │ file_size               │
         │ storage_key             │
         │ created_at              │
         └─────────────────────────┘
```

## Descripcion de Tablas

### customers

Almacena la informacion de los clientes.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| name | VARCHAR(255) | No | Nombre del cliente |
| identification | VARCHAR(100) | Yes | Identificacion unica (RUT, NIT, etc.) |
| active | BIT | No | Estado activo/inactivo (soft delete) |
| created_at | DATETIME2 | No | Fecha de creacion |
| created_by | VARCHAR(100) | Yes | Usuario que creo el registro |
| updated_at | DATETIME2 | Yes | Fecha de ultima actualizacion |
| updated_by | VARCHAR(100) | Yes | Usuario que actualizo el registro |

**Indices:**
- PK en `id`
- UNIQUE en `identification`
- INDEX en `active`

### document_tags

Tags/placeholders que seran reemplazados en los documentos.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| customer_id | BIGINT | No | FK a customers |
| type_id | SMALLINT | No | Tipo de tag (1=STATIC, 2=SQL, 3=IMAGE, 4=PDF) |
| tag | VARCHAR(100) | No | Nombre del placeholder ej: {{COMPANY_NAME}} |
| value | VARCHAR(MAX) | Yes | Valor actual del tag |
| default_value | VARCHAR(500) | Yes | Valor por defecto |
| description | VARCHAR(500) | Yes | Descripcion del tag |
| active | BIT | No | Estado activo/inactivo |
| created_at | DATETIME2 | No | Fecha de creacion |
| created_by | VARCHAR(100) | Yes | Usuario creador |
| updated_at | DATETIME2 | Yes | Fecha de actualizacion |
| updated_by | VARCHAR(100) | Yes | Usuario actualizador |

**Indices:**
- PK en `id`
- FK en `customer_id`
- UNIQUE en (`customer_id`, `tag`)
- INDEX en `type_id`

### templates

Plantillas de documentos Word.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| customer_id | BIGINT | No | FK a customers |
| name | VARCHAR(255) | No | Nombre de la plantilla |
| description | VARCHAR(1000) | Yes | Descripcion |
| file_name | VARCHAR(255) | Yes | Nombre del archivo |
| file_size | BIGINT | Yes | Tamano en bytes |
| s3_key | VARCHAR(500) | Yes | Key en S3 |
| storage_location | VARCHAR(20) | Yes | S3 o LOCAL |
| active | BIT | No | Estado activo |
| created_at | DATETIME2 | No | Fecha creacion |
| created_by | VARCHAR(100) | Yes | Usuario creador |
| updated_at | DATETIME2 | Yes | Fecha actualizacion |
| updated_by | VARCHAR(100) | Yes | Usuario actualizador |

**Indices:**
- PK en `id`
- FK en `customer_id`
- UNIQUE en (`customer_id`, `name`)

### tag_customizations

Personalizaciones de tags por plantilla.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| template_id | BIGINT | No | FK a templates |
| tag_id | BIGINT | No | FK a document_tags |
| custom_value | VARCHAR(MAX) | Yes | Valor personalizado para esta plantilla |
| sort_order | INT | Yes | Orden de procesamiento |
| active | BIT | No | Estado activo |
| created_at | DATETIME2 | No | Fecha creacion |
| created_by | VARCHAR(100) | Yes | Usuario creador |
| updated_at | DATETIME2 | Yes | Fecha actualizacion |
| updated_by | VARCHAR(100) | Yes | Usuario actualizador |

**Indices:**
- PK en `id`
- FK en `template_id`
- FK en `tag_id`
- UNIQUE en (`template_id`, `tag_id`)

### document_processes

Registro de procesamiento de documentos.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| customer_id | BIGINT | No | FK a customers |
| template_id | BIGINT | No | FK a templates |
| user_id | BIGINT | No | FK a users |
| status | VARCHAR(20) | No | NEW, PROCESSING, COMPLETED, FAILED |
| payload | NVARCHAR(MAX) | Yes | JSON con tags a reemplazar |
| result_storage_key | VARCHAR(500) | Yes | Key del resultado en S3 |
| result_storage_location | VARCHAR(20) | Yes | S3 o LOCAL |
| error_message | VARCHAR(MAX) | Yes | Mensaje de error si fallo |
| created_at | DATETIME2 | No | Fecha de creacion |
| started_at | DATETIME2 | Yes | Inicio del procesamiento |
| processed_at | DATETIME2 | Yes | Fin del procesamiento |
| processing_time_ms | BIGINT | Yes | Tiempo de procesamiento en ms |

**Indices:**
- PK en `id`
- FK en `customer_id`
- FK en `template_id`
- FK en `user_id`
- INDEX en `status`
- INDEX en `created_at`

### processed_files

Archivos generados por el procesamiento.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| process_id | BIGINT | No | FK a document_processes |
| file_name | VARCHAR(255) | No | Nombre del archivo |
| file_type | VARCHAR(20) | No | Tipo (DOCX, PDF) |
| file_size | BIGINT | No | Tamano en bytes |
| storage_key | VARCHAR(500) | No | Key en S3 |
| created_at | DATETIME2 | No | Fecha creacion |

**Indices:**
- PK en `id`
- FK en `process_id`

### users

Usuarios del sistema.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| username | VARCHAR(100) | No | Nombre de usuario |
| email | VARCHAR(255) | Yes | Email |
| role_id | BIGINT | Yes | FK a roles |
| active | BIT | No | Estado activo |
| created_at | DATETIME2 | No | Fecha creacion |

**Indices:**
- PK en `id`
- UNIQUE en `username`

### roles

Roles de usuario.

| Columna | Tipo | Nullable | Descripcion |
|---------|------|----------|-------------|
| id | BIGINT | No | PK autoincremental |
| name | VARCHAR(50) | No | Nombre del rol |
| description | VARCHAR(255) | Yes | Descripcion |

## Relaciones

| Tabla Padre | Tabla Hija | Relacion | Descripcion |
|-------------|------------|----------|-------------|
| customers | document_tags | 1:N | Cliente tiene muchos tags |
| customers | templates | 1:N | Cliente tiene muchas plantillas |
| customers | document_processes | 1:N | Cliente tiene muchos procesos |
| templates | tag_customizations | 1:N | Plantilla tiene muchas personalizaciones |
| document_tags | tag_customizations | 1:N | Tag tiene muchas personalizaciones |
| templates | document_processes | 1:N | Plantilla tiene muchos procesos |
| users | document_processes | 1:N | Usuario tiene muchos procesos |
| document_processes | processed_files | 1:N | Proceso tiene muchos archivos |
| roles | users | 1:N | Rol tiene muchos usuarios |

## Consideraciones de Performance

### Indices Recomendados

```sql
-- Para busquedas frecuentes de procesos
CREATE INDEX IX_document_processes_customer_status
ON document_processes (customer_id, status, created_at DESC);

-- Para el worker que busca procesos pendientes
CREATE INDEX IX_document_processes_status_created
ON document_processes (status, created_at ASC)
WHERE status = 'NEW';

-- Para busqueda de tags activos
CREATE INDEX IX_document_tags_customer_active
ON document_tags (customer_id, active)
WHERE active = 1;
```

### Particionamiento

Para tablas de alto volumen como `document_processes`, considerar:
- Particionamiento por fecha (mensual)
- Archivado de procesos antiguos

### Limpieza de Datos

```sql
-- Eliminar procesos antiguos (mas de 90 dias)
DELETE FROM processed_files
WHERE process_id IN (
    SELECT id FROM document_processes
    WHERE processed_at < DATEADD(day, -90, GETDATE())
);

DELETE FROM document_processes
WHERE processed_at < DATEADD(day, -90, GETDATE());
```
