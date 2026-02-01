package com.dunewave.dossier.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para documentación de la API.
 *
 * URLs de acceso:
 * - Swagger UI: http://localhost:8080/api/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8080/api/v3/api-docs
 * - OpenAPI YAML: http://localhost:8080/api/v3/api-docs.yaml
 */
@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:Dossier API}")
    private String applicationName;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(servers())
                .tags(tags())
                .components(new Components());
    }

    private Info apiInfo() {
        return new Info()
                .title("Dossier API")
                .description("""
                        ## Sistema de Procesamiento de Documentos

                        API REST para el procesamiento de documentos Word con reemplazo dinámico de placeholders.

                        ### Funcionalidades principales:
                        - **Customers**: Gestión de clientes
                        - **Templates**: Gestión de plantillas Word
                        - **Tags**: Gestión de placeholders/tags
                        - **Tag Customizations**: Personalización de tags por plantilla
                        - **Processes**: Procesamiento de documentos
                        - **Processed Files**: Descarga de archivos procesados

                        ### Flujo de trabajo:
                        1. Crear un **Customer**
                        2. Crear **Tags** para el customer
                        3. Subir una **Template** (documento Word con placeholders)
                        4. Opcionalmente crear **Tag Customizations**
                        5. Crear un **Process** para generar el documento
                        6. Descargar el **Processed File** resultante

                        ### Idiomas soportados:
                        - Español (por defecto)
                        - Inglés (usar header `Accept-Language: en` o `?lang=en`)
                        """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("Dunewave")
                        .email("soporte@dunewave.com")
                        .url("https://dunewave.com"))
                .license(new License()
                        .name("Propietario")
                        .url("https://dunewave.com/license"));
    }

    private List<Server> servers() {
        return List.of(
                new Server()
                        .url("http://localhost:8080/api")
                        .description("Servidor de Desarrollo"),
                new Server()
                        .url("https://api.dossier.dunewave.com")
                        .description("Servidor de Producción")
        );
    }

    private List<Tag> tags() {
        return List.of(
                new Tag()
                        .name("Customers")
                        .description("Gestión de clientes"),
                new Tag()
                        .name("Tags")
                        .description("Gestión de tags/placeholders de documentos"),
                new Tag()
                        .name("Tag Customizations")
                        .description("Personalización de tags por plantilla"),
                new Tag()
                        .name("Templates")
                        .description("Gestión de plantillas de documentos Word"),
                new Tag()
                        .name("Processes")
                        .description("Procesamiento de documentos"),
                new Tag()
                        .name("Processed Files")
                        .description("Archivos procesados/generados")
        );
    }
}
