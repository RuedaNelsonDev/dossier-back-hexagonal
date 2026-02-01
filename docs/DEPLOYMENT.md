# Guia de Despliegue

## Requisitos de Infraestructura

### Servidor de Aplicacion

- **CPU:** Minimo 2 cores, recomendado 4 cores
- **RAM:** Minimo 4GB, recomendado 8GB
- **Disco:** 50GB (para logs y almacenamiento temporal)
- **Java:** JDK 21 o superior

### Base de Datos

- **SQL Server** 2019 o superior
- RAM: Minimo 4GB dedicados
- Disco: Segun volumen de datos esperado

### AWS

- **S3 Bucket** para almacenamiento de archivos
- **IAM Role/User** con permisos de S3

### NATS (Opcional)

- **NATS Server** para resolucion dinamica de tags
- Puede correr en Docker o como servicio

## Configuracion de Produccion

### 1. Variables de Entorno

```bash
# Base de datos
export DB_URL="jdbc:sqlserver://db-server:1433;databaseName=dossier_prod;encrypt=true"
export DB_USERNAME="dossier_app"
export DB_PASSWORD="secure_password_here"

# AWS
export AWS_ACCESS_KEY_ID="AKIA..."
export AWS_SECRET_ACCESS_KEY="..."
export AWS_REGION="us-east-1"
export AWS_S3_BUCKET="dossier-prod-files"

# NATS
export NATS_URL="nats://nats-server:4222"

# Aplicacion
export SPRING_PROFILES_ACTIVE="prod"
export LOG_PATH="/var/log/dossier"
```

### 2. Construir la Aplicacion

```bash
./gradlew clean build -x test
```

El JAR se genera en `build/libs/dossier-back-hexagonal-1.0.0.jar`

### 3. Ejecutar

```bash
java -Xms2g -Xmx4g \
     -jar dossier-back-hexagonal-1.0.0.jar
```

## Docker

### Dockerfile

```dockerfile
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY build/libs/dossier-back-hexagonal-1.0.0.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xms2g -Xmx4g"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### Construir Imagen

```bash
docker build -t dossier-backend:1.0.0 .
```

### Ejecutar Container

```bash
docker run -d \
  --name dossier-backend \
  -p 8080:8080 \
  -e DB_URL="jdbc:sqlserver://host.docker.internal:1433;databaseName=dossier" \
  -e DB_USERNAME="sa" \
  -e DB_PASSWORD="password" \
  -e AWS_S3_BUCKET="my-bucket" \
  -e AWS_REGION="us-east-1" \
  -e SPRING_PROFILES_ACTIVE="prod" \
  -v /var/log/dossier:/app/logs \
  dossier-backend:1.0.0
```

### Docker Compose

```yaml
version: '3.8'

services:
  dossier-backend:
    image: dossier-backend:1.0.0
    ports:
      - "8080:8080"
    environment:
      - DB_URL=${DB_URL}
      - DB_USERNAME=${DB_USERNAME}
      - DB_PASSWORD=${DB_PASSWORD}
      - AWS_S3_BUCKET=${AWS_S3_BUCKET}
      - AWS_REGION=${AWS_REGION}
      - NATS_URL=nats://nats:4222
      - SPRING_PROFILES_ACTIVE=prod
      - LOG_PATH=/app/logs
    volumes:
      - dossier-logs:/app/logs
    depends_on:
      - nats
    restart: unless-stopped

  nats:
    image: nats:2.10-alpine
    ports:
      - "4222:4222"
    restart: unless-stopped

volumes:
  dossier-logs:
```

## Checklist de Despliegue

### Pre-Despliegue

- [ ] Base de datos creada y migraciones aplicadas
- [ ] Usuario de BD creado con permisos apropiados
- [ ] Bucket S3 creado con politicas de acceso
- [ ] Credenciales AWS configuradas
- [ ] Servidor NATS disponible (si aplica)
- [ ] Variables de entorno configuradas
- [ ] Certificados SSL configurados (si aplica)

### Despliegue

- [ ] Detener version anterior (si existe)
- [ ] Respaldo de base de datos
- [ ] Desplegar nueva version
- [ ] Verificar inicio de aplicacion en logs
- [ ] Verificar conexion a base de datos
- [ ] Verificar conexion a S3
- [ ] Verificar conexion a NATS (si aplica)

### Post-Despliegue

- [ ] Test de health check
- [ ] Test de endpoints principales
- [ ] Verificar procesamiento de documentos
- [ ] Monitorear logs por errores
- [ ] Verificar metricas de rendimiento

## Health Check

### Endpoint

```http
GET /api/actuator/health
```

### Respuesta Esperada

```json
{
  "status": "UP"
}
```

## Monitoreo

### Logs

```bash
# Ver logs en tiempo real
tail -f /var/log/dossier/dossier-back-hexagonal.log

# Ver solo errores
tail -f /var/log/dossier/dossier-back-hexagonal-error.log

# Buscar por correlationId
grep "correlationId=abc123" /var/log/dossier/dossier-back-hexagonal.log
```

### Metricas Clave

- Tiempo de respuesta de endpoints
- Numero de procesos en cola
- Tasa de errores de procesamiento
- Uso de memoria/CPU
- Conexiones a base de datos

## Rollback

### Pasos para Rollback

1. Detener version actual:
```bash
systemctl stop dossier-backend
# o
docker stop dossier-backend
```

2. Restaurar version anterior:
```bash
mv /opt/dossier/app.jar /opt/dossier/app.jar.failed
mv /opt/dossier/app.jar.backup /opt/dossier/app.jar
```

3. Iniciar version anterior:
```bash
systemctl start dossier-backend
```

4. Si es necesario, restaurar base de datos:
```bash
# Restaurar desde backup
```

## Escalamiento

### Horizontal

- La aplicacion es stateless
- Puede correr multiples instancias detras de un load balancer
- Configurar `app.processor.worker-enabled=false` en instancias que solo sirven API

### Vertical

- Ajustar `-Xmx` segun RAM disponible
- Aumentar `app.processor.max-concurrent-processes` segun CPUs
