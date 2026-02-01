package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.*;
import com.dunewave.dossier.application.dto.result.TemplateResult;
import com.dunewave.dossier.application.dto.result.UploadUrlResult;
import com.dunewave.dossier.application.port.in.document.ManageTemplatesUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.*;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/templates")
@Tag(name = "Templates", description = "Gestión de plantillas de documentos Word")
public class TemplateController {

    private final ManageTemplatesUseCase manageTemplatesUseCase;

    public TemplateController(ManageTemplatesUseCase manageTemplatesUseCase) {
        this.manageTemplatesUseCase = manageTemplatesUseCase;
    }

    @Operation(summary = "Crear plantilla", description = "Crea una nueva plantilla de documento Word")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Plantilla creada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Ya existe una plantilla con ese nombre")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<TemplateResult>> create(
            @Valid @RequestBody CreateTemplateRequest request) {
        log.debug("POST /templates - Creating template [customerId={}, name={}]",
                request.customerId(), request.name());

        CreateTemplateCommand command = new CreateTemplateCommand(
                request.customerId(),
                request.name(),
                request.description(),
                "system"
        );

        TemplateResult result = manageTemplatesUseCase.create(command);
        log.info("POST /templates - Template created [id={}]", result.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @Operation(summary = "Actualizar plantilla", description = "Actualiza los datos de una plantilla")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plantilla actualizada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plantilla no encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TemplateResult>> update(
            @Parameter(description = "ID de la plantilla") @PathVariable Long id,
            @Valid @RequestBody UpdateTemplateRequest request) {
        log.debug("PUT /templates/{} - Updating template [name={}]", id, request.name());

        UpdateTemplateCommand command = new UpdateTemplateCommand(
                request.name(),
                request.description(),
                "system"
        );

        TemplateResult result = manageTemplatesUseCase.update(id, command);
        log.info("PUT /templates/{} - Template updated", id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Eliminar plantilla", description = "Elimina una plantilla (soft delete)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plantilla eliminada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plantilla no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "ID de la plantilla") @PathVariable Long id) {
        log.debug("DELETE /templates/{} - Deleting template", id);
        manageTemplatesUseCase.delete(id);
        log.info("DELETE /templates/{} - Template deleted", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Template deleted successfully"));
    }

    @Operation(summary = "Obtener plantilla por ID", description = "Obtiene los datos de una plantilla específica")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plantilla encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plantilla no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TemplateResult>> findById(
            @Parameter(description = "ID de la plantilla") @PathVariable Long id) {
        log.debug("GET /templates/{} - Finding template", id);
        TemplateResult result = manageTemplatesUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Listar plantillas por cliente", description = "Obtiene todas las plantillas de un cliente")
    @GetMapping
    public ResponseEntity<ApiResponse<List<TemplateResult>>> findByCustomerId(
            @Parameter(description = "ID del cliente") @RequestParam Long customerId) {
        log.debug("GET /templates - Finding templates [customerId={}]", customerId);

        List<TemplateResult> results = manageTemplatesUseCase.findByCustomerId(customerId);
        log.debug("GET /templates - Found {} templates", results.size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @Operation(
            summary = "Generar URL de subida",
            description = "Genera una URL pre-firmada de S3 para subir el archivo de la plantilla"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "URL de subida generada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plantilla no encontrada")
    })
    @PostMapping("/{id}/upload-url")
    public ResponseEntity<ApiResponse<UploadUrlResult>> generateUploadUrl(
            @Parameter(description = "ID de la plantilla") @PathVariable Long id,
            @Valid @RequestBody FileUploadRequest request) {
        log.debug("POST /templates/{}/upload-url - Generating upload URL [fileName={}, contentType={}]",
                id, request.fileName(), request.contentType());

        FileUploadCommand command = new FileUploadCommand(
                request.fileName(),
                request.contentType(),
                request.fileSize()
        );

        UploadUrlResult result = manageTemplatesUseCase.generateUploadUrls(id, command);
        log.info("POST /templates/{}/upload-url - Upload URL generated", id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(
            summary = "Confirmar subida de archivo",
            description = "Confirma que el archivo fue subido correctamente a S3"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Subida confirmada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plantilla no encontrada")
    })
    @PostMapping("/{id}/confirm-upload")
    public ResponseEntity<ApiResponse<Void>> confirmUpload(
            @Parameter(description = "ID de la plantilla") @PathVariable Long id,
            @Valid @RequestBody ConfirmUploadRequest request) {
        log.debug("POST /templates/{}/confirm-upload - Confirming upload [fileName={}, fileSize={}]",
                id, request.fileName(), request.fileSize());

        ConfirmUploadCommand command = new ConfirmUploadCommand(
                request.fileName(),
                request.fileSize(),
                request.s3Key(),
                "system"
        );

        manageTemplatesUseCase.confirmFileUpload(id, command);
        log.info("POST /templates/{}/confirm-upload - Upload confirmed", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Upload confirmed successfully"));
    }

    @Operation(
            summary = "Obtener URL de descarga",
            description = "Genera una URL pre-firmada para descargar el archivo de la plantilla"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "URL de descarga generada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plantilla no encontrada")
    })
    @GetMapping("/{id}/download-url")
    public ResponseEntity<ApiResponse<Map<String, String>>> getDownloadUrl(
            @Parameter(description = "ID de la plantilla") @PathVariable Long id) {
        log.debug("GET /templates/{}/download-url - Getting download URL", id);
        String downloadUrl = manageTemplatesUseCase.getDownloadUrl(id);
        log.debug("GET /templates/{}/download-url - Download URL generated", id);
        return ResponseEntity.ok(ApiResponse.success(Map.of("downloadUrl", downloadUrl)));
    }
}
