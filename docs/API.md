# API Documentation

Base URL: `http://localhost:8080/api`

## Documentacion Interactiva

La API cuenta con documentacion interactiva mediante Swagger/OpenAPI:

| Recurso | URL |
|---------|-----|
| **Swagger UI** | http://localhost:8080/api/swagger-ui.html |
| **OpenAPI JSON** | http://localhost:8080/api/v3/api-docs |
| **OpenAPI YAML** | http://localhost:8080/api/v3/api-docs.yaml |

Swagger UI permite:
- Explorar todos los endpoints disponibles
- Ver ejemplos de request/response
- Probar endpoints directamente desde el navegador
- Descargar la especificacion OpenAPI

---

## Customers

### Create Customer

```http
POST /customers
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Acme Corporation",
  "identification": "RUT-12345678-9"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Acme Corporation",
    "identification": "RUT-12345678-9",
    "active": true,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": null
  }
}
```

### Update Customer

```http
PUT /customers/{id}
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Acme Corporation Updated",
  "identification": "RUT-12345678-9"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Acme Corporation Updated",
    "identification": "RUT-12345678-9",
    "active": true,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T11:00:00"
  }
}
```

### Delete Customer

```http
DELETE /customers/{id}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Customer deleted successfully"
}
```

### Get Customer by ID

```http
GET /customers/{id}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Acme Corporation",
    "identification": "RUT-12345678-9",
    "active": true,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": null
  }
}
```

### Get All Customers

```http
GET /customers
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Acme Corporation",
      "identification": "RUT-12345678-9",
      "active": true,
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": null
    }
  ]
}
```

---

## Tags

### Create Tag

```http
POST /tags
Content-Type: application/json
```

**Request Body:**
```json
{
  "customerId": 1,
  "typeId": 1,
  "tag": "{{COMPANY_NAME}}",
  "value": "Acme Corporation",
  "defaultValue": "Company Name",
  "description": "Nombre de la empresa"
}
```

**Tag Types:**
- `1` - STATIC (texto estatico)
- `2` - SQL (consulta SQL)
- `3` - IMAGE (imagen)
- `4` - PDF (documento PDF)

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "customerId": 1,
    "typeId": 1,
    "typeName": "STATIC",
    "tag": "{{COMPANY_NAME}}",
    "value": "Acme Corporation",
    "defaultValue": "Company Name",
    "description": "Nombre de la empresa",
    "active": true
  }
}
```

### Update Tag

```http
PUT /tags/{id}
Content-Type: application/json
```

**Request Body:**
```json
{
  "value": "New Acme Corporation",
  "defaultValue": "Company Name",
  "description": "Nombre actualizado de la empresa"
}
```

### Delete Tag

```http
DELETE /tags/{id}
```

### Get Tag by ID

```http
GET /tags/{id}
```

### Get Tags by Customer

```http
GET /tags?customerId={customerId}&typeId={typeId}
```

**Query Parameters:**
- `customerId` (required): ID del cliente
- `typeId` (optional): Filtrar por tipo de tag

---

## Tag Customizations

Personalizaciones de tags especificas por plantilla.

### Create Tag Customization

```http
POST /tag-customizations
Content-Type: application/json
```

**Request Body:**
```json
{
  "templateId": 1,
  "tagId": 1,
  "customValue": "Valor personalizado para esta plantilla",
  "sortOrder": 1
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "templateId": 1,
    "tagId": 1,
    "tagName": "{{COMPANY_NAME}}",
    "customValue": "Valor personalizado para esta plantilla",
    "sortOrder": 1,
    "active": true
  }
}
```

### Update Tag Customization

```http
PUT /tag-customizations/{id}
Content-Type: application/json
```

### Delete Tag Customization

```http
DELETE /tag-customizations/{id}
```

### Get Tag Customization by ID

```http
GET /tag-customizations/{id}
```

### Get Customizations by Template

```http
GET /tag-customizations?templateId={templateId}
```

---

## Templates

### Create Template

```http
POST /templates
Content-Type: application/json
```

**Request Body:**
```json
{
  "customerId": 1,
  "name": "Contrato de Servicios",
  "description": "Plantilla para contratos de servicio"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "customerId": 1,
    "name": "Contrato de Servicios",
    "description": "Plantilla para contratos de servicio",
    "fileName": null,
    "fileSize": null,
    "hasFile": false,
    "active": true,
    "createdAt": "2024-01-15T10:30:00"
  }
}
```

### Update Template

```http
PUT /templates/{id}
Content-Type: application/json
```

### Delete Template

```http
DELETE /templates/{id}
```

### Get Template by ID

```http
GET /templates/{id}
```

### Get Templates by Customer

```http
GET /templates?customerId={customerId}
```

### Generate Upload URL

Genera una URL pre-firmada para subir el archivo de plantilla directamente a S3.

```http
POST /templates/{id}/upload-url
Content-Type: application/json
```

**Request Body:**
```json
{
  "fileName": "contrato_servicios.docx",
  "contentType": "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
  "fileSize": 102400
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "uploadUrl": "https://bucket.s3.amazonaws.com/templates/1/abc123_contrato.docx?...",
    "s3Key": "templates/1/abc123_contrato_servicios.docx",
    "fileName": "contrato_servicios.docx",
    "expirationMinutes": 60
  }
}
```

### Confirm Upload

Confirma que el archivo fue subido exitosamente.

```http
POST /templates/{id}/confirm-upload
Content-Type: application/json
```

**Request Body:**
```json
{
  "fileName": "contrato_servicios.docx",
  "fileSize": 102400,
  "s3Key": "templates/1/abc123_contrato_servicios.docx"
}
```

### Get Download URL

```http
GET /templates/{id}/download-url
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "downloadUrl": "https://bucket.s3.amazonaws.com/templates/1/abc123_contrato.docx?..."
  }
}
```

---

## Processes

### Create Process

Crea un nuevo proceso de documento para ser procesado.

```http
POST /processes
Content-Type: application/json
```

**Request Body:**
```json
{
  "customerId": 1,
  "templateId": 1,
  "userId": 1,
  "tagOverrides": {
    "{{COMPANY_NAME}}": "Valor sobreescrito"
  }
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "customerId": 1,
    "templateId": 1,
    "templateName": "Contrato de Servicios",
    "userId": 1,
    "status": "NEW",
    "createdAt": "2024-01-15T10:30:00",
    "startedAt": null,
    "processedAt": null,
    "processingTimeMs": null,
    "errorMessage": null
  }
}
```

### Get Process by ID

```http
GET /processes/{id}
```

### Get Processes by Customer

```http
GET /processes?customerId={customerId}&page={page}&size={size}
```

**Query Parameters:**
- `customerId` (required): ID del cliente
- `page` (optional, default: 0): Numero de pagina
- `size` (optional, default: 20): Tamano de pagina

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [...],
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5,
    "hasNext": true,
    "hasPrevious": false
  }
}
```

### Get Processes by Status

```http
GET /processes/status/{status}?page={page}&size={size}
```

**Status Values:**
- `NEW` - Proceso nuevo, pendiente
- `PROCESSING` - En procesamiento
- `COMPLETED` - Completado exitosamente
- `FAILED` - Fallido

### Get Process Download URL

```http
GET /processes/{id}/download-url
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "downloadUrl": "https://bucket.s3.amazonaws.com/processed/123_result.docx?..."
  }
}
```

---

## Processed Files

### Get Files by Process

```http
GET /processed-files/process/{processId}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "processId": 1,
      "fileName": "contrato_procesado.docx",
      "fileType": "DOCX",
      "fileSize": 105000,
      "storageKey": "processed/123_contrato.docx",
      "createdAt": "2024-01-15T10:35:00"
    }
  ]
}
```

### Get File Download URL

```http
GET /processed-files/{id}/download-url
```

---

## Error Responses

### 400 Bad Request

```json
{
  "success": false,
  "error": "Validation failed",
  "message": "Name is required"
}
```

### 404 Not Found

```json
{
  "success": false,
  "error": "Customer with id 999 not found"
}
```

### 409 Conflict

```json
{
  "success": false,
  "error": "Customer with identification RUT-12345678-9 already exists"
}
```

### 500 Internal Server Error

```json
{
  "success": false,
  "error": "Internal server error",
  "message": "An unexpected error occurred"
}
```

---

## Headers

### Request Headers

| Header | Description |
|--------|-------------|
| `Content-Type` | `application/json` para requests con body |
| `X-Correlation-Id` | ID de correlacion para trazabilidad (opcional) |

### Response Headers

| Header | Description |
|--------|-------------|
| `X-Correlation-Id` | ID de correlacion de la solicitud |
