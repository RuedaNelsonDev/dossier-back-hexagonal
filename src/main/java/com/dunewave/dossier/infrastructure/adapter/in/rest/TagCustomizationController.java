package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.CreateTagCustomizationCommand;
import com.dunewave.dossier.application.dto.command.UpdateTagCustomizationCommand;
import com.dunewave.dossier.application.dto.result.TagCustomizationResult;
import com.dunewave.dossier.application.port.in.document.ManageTagCustomizationsUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.CreateTagCustomizationRequest;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.UpdateTagCustomizationRequest;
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

@Slf4j
@RestController
@RequestMapping("/tag-customizations")
@Tag(name = "Tag Customizations", description = "Personalización de tags por plantilla")
public class TagCustomizationController {

    private final ManageTagCustomizationsUseCase manageTagCustomizationsUseCase;

    public TagCustomizationController(ManageTagCustomizationsUseCase manageTagCustomizationsUseCase) {
        this.manageTagCustomizationsUseCase = manageTagCustomizationsUseCase;
    }

    @Operation(
            summary = "Crear personalización de tag",
            description = "Crea una personalización de tag específica para una plantilla"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Personalización creada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Ya existe personalización para este tag y plantilla")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<TagCustomizationResult>> create(
            @Valid @RequestBody CreateTagCustomizationRequest request) {
        log.debug("POST /tag-customizations - Creating customization [templateId={}, tagId={}]",
                request.templateId(), request.tagId());

        CreateTagCustomizationCommand command = new CreateTagCustomizationCommand(
                request.templateId(),
                request.tagId(),
                request.customValue(),
                request.sortOrder(),
                "system"
        );

        TagCustomizationResult result = manageTagCustomizationsUseCase.create(command);
        log.info("POST /tag-customizations - Customization created [id={}]", result.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @Operation(summary = "Actualizar personalización", description = "Actualiza una personalización de tag")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Personalización actualizada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Personalización no encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagCustomizationResult>> update(
            @Parameter(description = "ID de la personalización") @PathVariable Long id,
            @Valid @RequestBody UpdateTagCustomizationRequest request) {
        log.debug("PUT /tag-customizations/{} - Updating customization", id);

        UpdateTagCustomizationCommand command = new UpdateTagCustomizationCommand(
                request.customValue(),
                request.sortOrder(),
                "system"
        );

        TagCustomizationResult result = manageTagCustomizationsUseCase.update(id, command);
        log.info("PUT /tag-customizations/{} - Customization updated", id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Eliminar personalización", description = "Elimina una personalización de tag")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Personalización eliminada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Personalización no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "ID de la personalización") @PathVariable Long id) {
        log.debug("DELETE /tag-customizations/{} - Deleting customization", id);
        manageTagCustomizationsUseCase.delete(id);
        log.info("DELETE /tag-customizations/{} - Customization deleted", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Tag customization deleted successfully"));
    }

    @Operation(summary = "Obtener personalización por ID", description = "Obtiene una personalización específica")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Personalización encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Personalización no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TagCustomizationResult>> findById(
            @Parameter(description = "ID de la personalización") @PathVariable Long id) {
        log.debug("GET /tag-customizations/{} - Finding customization", id);
        TagCustomizationResult result = manageTagCustomizationsUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Listar personalizaciones por plantilla", description = "Obtiene todas las personalizaciones de una plantilla")
    @GetMapping
    public ResponseEntity<ApiResponse<List<TagCustomizationResult>>> findByTemplateId(
            @Parameter(description = "ID de la plantilla") @RequestParam Long templateId) {
        log.debug("GET /tag-customizations - Finding customizations [templateId={}]", templateId);

        List<TagCustomizationResult> results = manageTagCustomizationsUseCase.findByTemplateId(templateId);
        log.debug("GET /tag-customizations - Found {} customizations", results.size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }
}
