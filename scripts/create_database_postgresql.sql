-- =====================================================
-- DOSSIER DATABASE - PostgreSQL
-- Script de creación de base de datos
-- =====================================================
--
-- SOPORTE MULTILENGUAJE (UTF-8):
-- Este script usa UTF-8 para soportar caracteres de cualquier idioma:
-- - Español, Inglés, Francés, Alemán, Portugués
-- - Árabe (العربية), Hebreo (עברית)
-- - Chino (中文), Japonés (日本語), Coreano (한국어)
-- - Ruso (Русский), Griego (Ελληνικά)
-- - Y cualquier otro idioma Unicode
--
-- PostgreSQL usa VARCHAR/TEXT con UTF-8 nativo (equivalente a NVARCHAR de SQL Server)
-- =====================================================

-- =====================================================
-- CREAR BASE DE DATOS CON UTF-8 (ejecutar como superusuario)
-- =====================================================
-- CREATE DATABASE dossier_db
--     WITH
--     ENCODING = 'UTF8'
--     LC_COLLATE = 'en_US.UTF-8'
--     LC_CTYPE = 'en_US.UTF-8'
--     TEMPLATE = template0;

-- Para Windows, usar:
-- CREATE DATABASE dossier_db
--     WITH
--     ENCODING = 'UTF8'
--     LC_COLLATE = 'Spanish_Spain.1252'
--     LC_CTYPE = 'Spanish_Spain.1252'
--     TEMPLATE = template0;

-- Conectar a la base de datos antes de ejecutar el resto
-- \c dossier_db

-- Verificar encoding (debe mostrar UTF8)
-- SHOW server_encoding;

-- =====================================================
-- EXTENSIONES
-- =====================================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =====================================================
-- TABLA: roles
-- =====================================================
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255)
);

-- Índices
CREATE UNIQUE INDEX IX_roles_name ON roles(name);

-- Datos iniciales
INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'Administrador del sistema'),
    ('USER', 'Usuario estándar'),
    ('VIEWER', 'Solo lectura');

-- =====================================================
-- TABLA: users
-- =====================================================
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    role_id BIGINT REFERENCES roles(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índices
CREATE UNIQUE INDEX IX_users_username ON users(username);
CREATE INDEX IX_users_role_id ON users(role_id);
CREATE INDEX IX_users_active ON users(active);

-- Usuario de sistema
INSERT INTO users (username, email, role_id, active) VALUES
    ('system', 'system@dossier.local', 1, TRUE);

-- =====================================================
-- TABLA: customers
-- =====================================================
CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    identification VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR(100)
);

-- Índices
CREATE UNIQUE INDEX IX_customers_identification ON customers(identification) WHERE identification IS NOT NULL;
CREATE INDEX IX_customers_active ON customers(active);
CREATE INDEX IX_customers_name ON customers(name);

-- =====================================================
-- TABLA: document_tags
-- =====================================================
CREATE TABLE document_tags (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    type_id SMALLINT NOT NULL DEFAULT 1,
    tag VARCHAR(100) NOT NULL,
    value TEXT,
    default_value VARCHAR(500),
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),

    CONSTRAINT CK_document_tags_type CHECK (type_id IN (1, 2, 3, 4))
);

-- Comentarios para los tipos
COMMENT ON COLUMN document_tags.type_id IS '1=STATIC, 2=SQL, 3=IMAGE, 4=PDF';

-- Índices
CREATE UNIQUE INDEX IX_document_tags_customer_tag ON document_tags(customer_id, tag);
CREATE INDEX IX_document_tags_customer_id ON document_tags(customer_id);
CREATE INDEX IX_document_tags_type_id ON document_tags(type_id);
CREATE INDEX IX_document_tags_active ON document_tags(active);
CREATE INDEX IX_document_tags_customer_active ON document_tags(customer_id, active) WHERE active = TRUE;

-- =====================================================
-- TABLA: templates
-- =====================================================
CREATE TABLE templates (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    file_name VARCHAR(255),
    file_size BIGINT,
    s3_key VARCHAR(500),
    storage_location VARCHAR(20) DEFAULT 'S3',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),

    CONSTRAINT CK_templates_storage CHECK (storage_location IN ('S3', 'LOCAL'))
);

-- Índices
CREATE UNIQUE INDEX IX_templates_customer_name ON templates(customer_id, name);
CREATE INDEX IX_templates_customer_id ON templates(customer_id);
CREATE INDEX IX_templates_active ON templates(active);

-- =====================================================
-- TABLA: tag_customizations
-- =====================================================
CREATE TABLE tag_customizations (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL REFERENCES templates(id) ON DELETE CASCADE,
    tag_id BIGINT NOT NULL REFERENCES document_tags(id) ON DELETE CASCADE,
    custom_value TEXT,
    sort_order INTEGER DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR(100)
);

-- Índices
CREATE UNIQUE INDEX IX_tag_customizations_template_tag ON tag_customizations(template_id, tag_id);
CREATE INDEX IX_tag_customizations_template_id ON tag_customizations(template_id);
CREATE INDEX IX_tag_customizations_tag_id ON tag_customizations(tag_id);
CREATE INDEX IX_tag_customizations_sort_order ON tag_customizations(template_id, sort_order);

-- =====================================================
-- TABLA: document_processes
-- =====================================================
CREATE TABLE document_processes (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    template_id BIGINT NOT NULL REFERENCES templates(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    payload JSONB,
    result_storage_key VARCHAR(500),
    result_storage_location VARCHAR(20),
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    processed_at TIMESTAMP,
    processing_time_ms BIGINT,

    CONSTRAINT CK_document_processes_status CHECK (status IN ('NEW', 'PROCESSING', 'COMPLETED', 'FAILED')),
    CONSTRAINT CK_document_processes_storage CHECK (result_storage_location IN ('S3', 'LOCAL') OR result_storage_location IS NULL)
);

-- Índices
CREATE INDEX IX_document_processes_customer_id ON document_processes(customer_id);
CREATE INDEX IX_document_processes_template_id ON document_processes(template_id);
CREATE INDEX IX_document_processes_user_id ON document_processes(user_id);
CREATE INDEX IX_document_processes_status ON document_processes(status);
CREATE INDEX IX_document_processes_created_at ON document_processes(created_at DESC);
CREATE INDEX IX_document_processes_customer_status ON document_processes(customer_id, status, created_at DESC);
CREATE INDEX IX_document_processes_status_created ON document_processes(status, created_at ASC) WHERE status = 'NEW';

-- =====================================================
-- TABLA: processed_files
-- =====================================================
CREATE TABLE processed_files (
    id BIGSERIAL PRIMARY KEY,
    process_id BIGINT NOT NULL REFERENCES document_processes(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(20) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_key VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT CK_processed_files_type CHECK (file_type IN ('DOCX', 'PDF'))
);

-- Índices
CREATE INDEX IX_processed_files_process_id ON processed_files(process_id);
CREATE INDEX IX_processed_files_file_type ON processed_files(file_type);

-- =====================================================
-- FUNCIONES ÚTILES
-- =====================================================

-- Función para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers para updated_at
CREATE TRIGGER update_customers_updated_at
    BEFORE UPDATE ON customers
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_document_tags_updated_at
    BEFORE UPDATE ON document_tags
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_templates_updated_at
    BEFORE UPDATE ON templates
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_tag_customizations_updated_at
    BEFORE UPDATE ON tag_customizations
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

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
JOIN customers c ON dp.customer_id = c.id
JOIN templates t ON dp.template_id = t.id
JOIN users u ON dp.user_id = u.id;

-- Vista de tags activos por cliente
CREATE VIEW vw_customer_tags AS
SELECT
    c.id AS customer_id,
    c.name AS customer_name,
    dt.id AS tag_id,
    dt.tag,
    dt.type_id,
    CASE dt.type_id
        WHEN 1 THEN 'STATIC'
        WHEN 2 THEN 'SQL'
        WHEN 3 THEN 'IMAGE'
        WHEN 4 THEN 'PDF'
    END AS tag_type,
    dt.value,
    dt.default_value
FROM customers c
JOIN document_tags dt ON c.id = dt.customer_id
WHERE c.active = TRUE AND dt.active = TRUE;

-- =====================================================
-- PROCEDIMIENTOS DE LIMPIEZA
-- =====================================================

-- Función para limpiar procesos antiguos
CREATE OR REPLACE FUNCTION cleanup_old_processes(days_to_keep INTEGER DEFAULT 90)
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    -- Primero eliminar archivos procesados
    DELETE FROM processed_files
    WHERE process_id IN (
        SELECT id FROM document_processes
        WHERE processed_at < CURRENT_TIMESTAMP - (days_to_keep || ' days')::INTERVAL
        AND status IN ('COMPLETED', 'FAILED')
    );

    -- Luego eliminar procesos
    DELETE FROM document_processes
    WHERE processed_at < CURRENT_TIMESTAMP - (days_to_keep || ' days')::INTERVAL
    AND status IN ('COMPLETED', 'FAILED');

    GET DIAGNOSTICS deleted_count = ROW_COUNT;

    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- =====================================================
-- PERMISOS (ajustar según usuario de aplicación)
-- =====================================================

-- Crear usuario de aplicación (ajustar password)
-- CREATE USER dossier_app WITH PASSWORD 'your_secure_password';

-- Otorgar permisos
-- GRANT CONNECT ON DATABASE dossier_db TO dossier_app;
-- GRANT USAGE ON SCHEMA public TO dossier_app;
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO dossier_app;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO dossier_app;

-- =====================================================
-- DATOS DE PRUEBA (opcional - descomentar si necesario)
-- =====================================================

/*
-- Cliente de prueba (Español)
INSERT INTO customers (name, identification, created_by)
VALUES ('Empresa Demo', '12345678-9', 'system');

-- Cliente de prueba (Árabe) - Demuestra soporte UTF-8
INSERT INTO customers (name, identification, created_by)
VALUES ('شركة تجريبية', 'AR-123456', 'system');

-- Cliente de prueba (Chino)
INSERT INTO customers (name, identification, created_by)
VALUES ('演示公司', 'CN-789012', 'system');

-- Cliente de prueba (Ruso)
INSERT INTO customers (name, identification, created_by)
VALUES ('Демо Компания', 'RU-345678', 'system');

-- Tags de prueba (multilenguaje)
INSERT INTO document_tags (customer_id, type_id, tag, value, default_value, description, created_by)
VALUES
    (1, 1, '{{COMPANY_NAME}}', 'Empresa Demo S.A.', 'N/A', 'Nombre de la empresa', 'system'),
    (1, 1, '{{DATE}}', NULL, 'Fecha actual', 'Fecha del documento', 'system'),
    (1, 2, '{{SQL_QUERY}}', 'SELECT name FROM customers WHERE id = 1', NULL, 'Consulta SQL dinámica', 'system'),
    -- Tag con valor en árabe
    (2, 1, '{{اسم_الشركة}}', 'شركة تجريبية المحدودة', 'غير متوفر', 'اسم الشركة بالعربية', 'system'),
    -- Tag con valor en chino
    (3, 1, '{{公司名称}}', '演示有限公司', '不适用', '中文公司名称', 'system');

-- Plantilla de prueba
INSERT INTO templates (customer_id, name, description, created_by)
VALUES
    (1, 'Contrato Estándar', 'Plantilla de contrato base', 'system'),
    (2, 'عقد قياسي', 'قالب العقد الأساسي', 'system'),
    (3, '标准合同', '基本合同模板', 'system');
*/

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================

-- Verificación de estructura
SELECT 'Base de datos creada exitosamente' AS status;
SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' ORDER BY table_name;

-- Verificación de encoding UTF-8
SELECT
    'Encoding: ' || pg_encoding_to_char(encoding) AS database_encoding,
    'Collate: ' || datcollate AS collation,
    'Ctype: ' || datctype AS ctype
FROM pg_database
WHERE datname = current_database();

-- Test de caracteres multilenguaje (descomentar para probar)
/*
INSERT INTO customers (name, identification, created_by) VALUES
    ('Test العربية', 'TEST-AR', 'system'),      -- Árabe
    ('Test 中文', 'TEST-ZH', 'system'),          -- Chino
    ('Test עברית', 'TEST-HE', 'system'),         -- Hebreo
    ('Test Ελληνικά', 'TEST-EL', 'system'),      -- Griego
    ('Test 日本語', 'TEST-JA', 'system'),         -- Japonés
    ('Test 한국어', 'TEST-KO', 'system'),         -- Coreano
    ('Test Русский', 'TEST-RU', 'system');       -- Ruso

SELECT id, name, identification FROM customers WHERE identification LIKE 'TEST-%';
*/
