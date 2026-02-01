-- =====================================================
-- DOSSIER DATABASE - SQL Server
-- Script de creación de base de datos
-- =====================================================
--
-- SOPORTE MULTILENGUAJE (Unicode):
-- Este script usa NVARCHAR para soportar caracteres de cualquier idioma:
-- - Español, Inglés, Francés, Alemán, Portugués
-- - Árabe (العربية), Hebreo (עברית)
-- - Chino (中文), Japonés (日本語), Coreano (한국어)
-- - Ruso (Русский), Griego (Ελληνικά)
-- - Y cualquier otro idioma Unicode
--
-- NVARCHAR usa UTF-16, soportando todos los caracteres Unicode
-- =====================================================

-- =====================================================
-- CREAR BASE DE DATOS
-- =====================================================
USE master;
GO

-- Eliminar si existe (CUIDADO en producción)
IF EXISTS (SELECT name FROM sys.databases WHERE name = N'dossier_db')
BEGIN
    ALTER DATABASE dossier_db SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE dossier_db;
END
GO

-- Crear base de datos con collation para Unicode
CREATE DATABASE dossier_db
    COLLATE Latin1_General_100_CI_AS_SC_UTF8;
GO

USE dossier_db;
GO

-- =====================================================
-- TABLA: roles
-- =====================================================
CREATE TABLE roles (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(50) NOT NULL,
    description NVARCHAR(255) NULL
);
GO

-- Índices
CREATE UNIQUE INDEX IX_roles_name ON roles(name);
GO

-- Datos iniciales
INSERT INTO roles (name, description) VALUES
    (N'ADMIN', N'Administrador del sistema'),
    (N'USER', N'Usuario estándar'),
    (N'VIEWER', N'Solo lectura');
GO

-- =====================================================
-- TABLA: users
-- =====================================================
CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(100) NOT NULL,
    email NVARCHAR(255) NULL,
    role_id BIGINT NULL,
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),

    CONSTRAINT FK_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
);
GO

-- Índices
CREATE UNIQUE INDEX IX_users_username ON users(username);
CREATE INDEX IX_users_role_id ON users(role_id);
CREATE INDEX IX_users_active ON users(active);
GO

-- Usuario de sistema
INSERT INTO users (username, email, role_id, active) VALUES
    (N'system', N'system@dossier.local', 1, 1);
GO

-- =====================================================
-- TABLA: customers
-- =====================================================
CREATE TABLE customers (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    identification NVARCHAR(100) NULL,
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    created_by NVARCHAR(100) NULL,
    updated_at DATETIME2 NULL,
    updated_by NVARCHAR(100) NULL
);
GO

-- Índices
CREATE UNIQUE INDEX IX_customers_identification ON customers(identification) WHERE identification IS NOT NULL;
CREATE INDEX IX_customers_active ON customers(active);
CREATE INDEX IX_customers_name ON customers(name);
GO

-- =====================================================
-- TABLA: document_tags
-- =====================================================
CREATE TABLE document_tags (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    type_id SMALLINT NOT NULL DEFAULT 1,
    tag NVARCHAR(100) NOT NULL,
    value NVARCHAR(MAX) NULL,
    default_value NVARCHAR(500) NULL,
    description NVARCHAR(500) NULL,
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    created_by NVARCHAR(100) NULL,
    updated_at DATETIME2 NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT FK_document_tags_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT CK_document_tags_type CHECK (type_id IN (1, 2, 3, 4))
);
GO

-- Comentario para los tipos
EXEC sp_addextendedproperty
    @name = N'MS_Description',
    @value = N'1=STATIC, 2=SQL, 3=IMAGE, 4=PDF',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE',  @level1name = N'document_tags',
    @level2type = N'COLUMN', @level2name = N'type_id';
GO

-- Índices
CREATE UNIQUE INDEX IX_document_tags_customer_tag ON document_tags(customer_id, tag);
CREATE INDEX IX_document_tags_customer_id ON document_tags(customer_id);
CREATE INDEX IX_document_tags_type_id ON document_tags(type_id);
CREATE INDEX IX_document_tags_active ON document_tags(active);
CREATE INDEX IX_document_tags_customer_active ON document_tags(customer_id, active) WHERE active = 1;
GO

-- =====================================================
-- TABLA: templates
-- =====================================================
CREATE TABLE templates (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    name NVARCHAR(255) NOT NULL,
    description NVARCHAR(1000) NULL,
    file_name NVARCHAR(255) NULL,
    file_size BIGINT NULL,
    s3_key NVARCHAR(500) NULL,
    storage_location NVARCHAR(20) NULL DEFAULT N'S3',
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    created_by NVARCHAR(100) NULL,
    updated_at DATETIME2 NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT FK_templates_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT CK_templates_storage CHECK (storage_location IN (N'S3', N'LOCAL') OR storage_location IS NULL)
);
GO

-- Índices
CREATE UNIQUE INDEX IX_templates_customer_name ON templates(customer_id, name);
CREATE INDEX IX_templates_customer_id ON templates(customer_id);
CREATE INDEX IX_templates_active ON templates(active);
GO

-- =====================================================
-- TABLA: tag_customizations
-- =====================================================
CREATE TABLE tag_customizations (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    template_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    custom_value NVARCHAR(MAX) NULL,
    sort_order INT NULL DEFAULT 0,
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    created_by NVARCHAR(100) NULL,
    updated_at DATETIME2 NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT FK_tag_customizations_template FOREIGN KEY (template_id) REFERENCES templates(id) ON DELETE CASCADE,
    CONSTRAINT FK_tag_customizations_tag FOREIGN KEY (tag_id) REFERENCES document_tags(id)
);
GO

-- Índices
CREATE UNIQUE INDEX IX_tag_customizations_template_tag ON tag_customizations(template_id, tag_id);
CREATE INDEX IX_tag_customizations_template_id ON tag_customizations(template_id);
CREATE INDEX IX_tag_customizations_tag_id ON tag_customizations(tag_id);
CREATE INDEX IX_tag_customizations_sort_order ON tag_customizations(template_id, sort_order);
GO

-- =====================================================
-- TABLA: document_processes
-- =====================================================
CREATE TABLE document_processes (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status NVARCHAR(20) NOT NULL DEFAULT N'NEW',
    payload NVARCHAR(MAX) NULL,
    result_storage_key NVARCHAR(500) NULL,
    result_storage_location NVARCHAR(20) NULL,
    error_message NVARCHAR(MAX) NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    started_at DATETIME2 NULL,
    processed_at DATETIME2 NULL,
    processing_time_ms BIGINT NULL,

    CONSTRAINT FK_document_processes_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT FK_document_processes_template FOREIGN KEY (template_id) REFERENCES templates(id),
    CONSTRAINT FK_document_processes_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT CK_document_processes_status CHECK (status IN (N'NEW', N'PROCESSING', N'COMPLETED', N'FAILED')),
    CONSTRAINT CK_document_processes_storage CHECK (result_storage_location IN (N'S3', N'LOCAL') OR result_storage_location IS NULL)
);
GO

-- Índices
CREATE INDEX IX_document_processes_customer_id ON document_processes(customer_id);
CREATE INDEX IX_document_processes_template_id ON document_processes(template_id);
CREATE INDEX IX_document_processes_user_id ON document_processes(user_id);
CREATE INDEX IX_document_processes_status ON document_processes(status);
CREATE INDEX IX_document_processes_created_at ON document_processes(created_at DESC);
CREATE INDEX IX_document_processes_customer_status ON document_processes(customer_id, status, created_at DESC);
CREATE INDEX IX_document_processes_status_created ON document_processes(status, created_at ASC) WHERE status = N'NEW';
GO

-- =====================================================
-- TABLA: processed_files
-- =====================================================
CREATE TABLE processed_files (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    process_id BIGINT NOT NULL,
    file_name NVARCHAR(255) NOT NULL,
    file_type NVARCHAR(20) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_key NVARCHAR(500) NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),

    CONSTRAINT FK_processed_files_process FOREIGN KEY (process_id) REFERENCES document_processes(id) ON DELETE CASCADE,
    CONSTRAINT CK_processed_files_type CHECK (file_type IN (N'DOCX', N'PDF'))
);
GO

-- Índices
CREATE INDEX IX_processed_files_process_id ON processed_files(process_id);
CREATE INDEX IX_processed_files_file_type ON processed_files(file_type);
GO

-- =====================================================
-- TRIGGER: Actualizar updated_at automáticamente
-- =====================================================
CREATE TRIGGER TR_customers_updated_at
ON customers
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE customers
    SET updated_at = GETDATE()
    FROM customers c
    INNER JOIN inserted i ON c.id = i.id;
END;
GO

CREATE TRIGGER TR_document_tags_updated_at
ON document_tags
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE document_tags
    SET updated_at = GETDATE()
    FROM document_tags dt
    INNER JOIN inserted i ON dt.id = i.id;
END;
GO

CREATE TRIGGER TR_templates_updated_at
ON templates
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE templates
    SET updated_at = GETDATE()
    FROM templates t
    INNER JOIN inserted i ON t.id = i.id;
END;
GO

CREATE TRIGGER TR_tag_customizations_updated_at
ON tag_customizations
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE tag_customizations
    SET updated_at = GETDATE()
    FROM tag_customizations tc
    INNER JOIN inserted i ON tc.id = i.id;
END;
GO

-- =====================================================
-- VISTAS ÚTILES
-- =====================================================

-- Vista de procesos con información completa
CREATE VIEW vw_document_processes_detail AS
SELECT
    dp.id AS process_id,
    dp.status,
    dp.created_at,
    dp.started_at,
    dp.processed_at,
    dp.processing_time_ms,
    dp.error_message,
    c.id AS customer_id,
    c.name AS customer_name,
    t.id AS template_id,
    t.name AS template_name,
    u.id AS user_id,
    u.username,
    (SELECT COUNT(*) FROM processed_files pf WHERE pf.process_id = dp.id) AS file_count
FROM document_processes dp
INNER JOIN customers c ON dp.customer_id = c.id
INNER JOIN templates t ON dp.template_id = t.id
INNER JOIN users u ON dp.user_id = u.id;
GO

-- Vista de tags activos por cliente
CREATE VIEW vw_customer_tags AS
SELECT
    c.id AS customer_id,
    c.name AS customer_name,
    dt.id AS tag_id,
    dt.tag,
    dt.type_id,
    CASE dt.type_id
        WHEN 1 THEN N'STATIC'
        WHEN 2 THEN N'SQL'
        WHEN 3 THEN N'IMAGE'
        WHEN 4 THEN N'PDF'
    END AS tag_type,
    dt.value,
    dt.default_value
FROM customers c
INNER JOIN document_tags dt ON c.id = dt.customer_id
WHERE c.active = 1 AND dt.active = 1;
GO

-- =====================================================
-- PROCEDIMIENTOS DE LIMPIEZA
-- =====================================================

-- Procedimiento para limpiar procesos antiguos
CREATE PROCEDURE sp_cleanup_old_processes
    @days_to_keep INT = 90
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @cutoff_date DATETIME2 = DATEADD(DAY, -@days_to_keep, GETDATE());
    DECLARE @deleted_count INT;

    BEGIN TRANSACTION;

    BEGIN TRY
        -- Primero eliminar archivos procesados
        DELETE FROM processed_files
        WHERE process_id IN (
            SELECT id FROM document_processes
            WHERE processed_at < @cutoff_date
            AND status IN (N'COMPLETED', N'FAILED')
        );

        -- Luego eliminar procesos
        DELETE FROM document_processes
        WHERE processed_at < @cutoff_date
        AND status IN (N'COMPLETED', N'FAILED');

        SET @deleted_count = @@ROWCOUNT;

        COMMIT TRANSACTION;

        SELECT @deleted_count AS deleted_processes;
    END TRY
    BEGIN CATCH
        ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
GO

-- =====================================================
-- PERMISOS (ajustar según usuario de aplicación)
-- =====================================================

-- Crear login y usuario de aplicación (ajustar password)
/*
USE master;
GO

CREATE LOGIN dossier_app WITH PASSWORD = 'YourSecurePassword123!';
GO

USE dossier_db;
GO

CREATE USER dossier_app FOR LOGIN dossier_app;
GO

-- Otorgar permisos
ALTER ROLE db_datareader ADD MEMBER dossier_app;
ALTER ROLE db_datawriter ADD MEMBER dossier_app;
GRANT EXECUTE TO dossier_app;
GO
*/

-- =====================================================
-- DATOS DE PRUEBA (opcional - descomentar si necesario)
-- =====================================================

/*
-- Cliente de prueba (Español)
INSERT INTO customers (name, identification, created_by)
VALUES (N'Empresa Demo', N'12345678-9', N'system');

-- Cliente de prueba (Árabe) - Demuestra soporte Unicode
INSERT INTO customers (name, identification, created_by)
VALUES (N'شركة تجريبية', N'AR-123456', N'system');

-- Cliente de prueba (Chino)
INSERT INTO customers (name, identification, created_by)
VALUES (N'演示公司', N'CN-789012', N'system');

-- Cliente de prueba (Ruso)
INSERT INTO customers (name, identification, created_by)
VALUES (N'Демо Компания', N'RU-345678', N'system');

-- Tags de prueba (multilenguaje)
INSERT INTO document_tags (customer_id, type_id, tag, value, default_value, description, created_by)
VALUES
    (1, 1, N'{{COMPANY_NAME}}', N'Empresa Demo S.A.', N'N/A', N'Nombre de la empresa', N'system'),
    (1, 1, N'{{DATE}}', NULL, N'Fecha actual', N'Fecha del documento', N'system'),
    (1, 2, N'{{SQL_QUERY}}', N'SELECT name FROM customers WHERE id = 1', NULL, N'Consulta SQL dinámica', N'system'),
    -- Tag con valor en árabe
    (2, 1, N'{{اسم_الشركة}}', N'شركة تجريبية المحدودة', N'غير متوفر', N'اسم الشركة بالعربية', N'system'),
    -- Tag con valor en chino
    (3, 1, N'{{公司名称}}', N'演示有限公司', N'不适用', N'中文公司名称', N'system');

-- Plantilla de prueba
INSERT INTO templates (customer_id, name, description, created_by)
VALUES
    (1, N'Contrato Estándar', N'Plantilla de contrato base', N'system'),
    (2, N'عقد قياسي', N'قالب العقد الأساسي', N'system'),
    (3, N'标准合同', N'基本合同模板', N'system');
*/

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================

-- Verificación de estructura
SELECT 'Base de datos creada exitosamente' AS status;

SELECT
    TABLE_NAME AS tabla,
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS c WHERE c.TABLE_NAME = t.TABLE_NAME) AS columnas
FROM INFORMATION_SCHEMA.TABLES t
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;

-- Verificar collation (debe soportar UTF-8)
SELECT
    name AS database_name,
    collation_name
FROM sys.databases
WHERE name = 'dossier_db';

-- Test de caracteres multilenguaje (descomentar para probar)
/*
INSERT INTO customers (name, identification, created_by) VALUES
    (N'Test العربية', N'TEST-AR', N'system'),      -- Árabe
    (N'Test 中文', N'TEST-ZH', N'system'),          -- Chino
    (N'Test עברית', N'TEST-HE', N'system'),         -- Hebreo
    (N'Test Ελληνικά', N'TEST-EL', N'system'),      -- Griego
    (N'Test 日本語', N'TEST-JA', N'system'),         -- Japonés
    (N'Test 한국어', N'TEST-KO', N'system'),         -- Coreano
    (N'Test Русский', N'TEST-RU', N'system');       -- Ruso

SELECT id, name, identification FROM customers WHERE identification LIKE N'TEST-%';
*/
GO

PRINT N'Script completado exitosamente.';
GO
