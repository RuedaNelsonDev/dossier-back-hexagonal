package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.CreateTagCommand;
import com.dunewave.dossier.application.dto.command.UpdateTagCommand;
import com.dunewave.dossier.application.dto.result.TagResult;
import com.dunewave.dossier.application.port.in.document.ManageTagsUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.CreateTagRequest;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.UpdateTagRequest;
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
@RequestMapping("/tags")
@Tag(name = "Tags", description = "Gestión de tags/placeholders de documentos")
public class DocumentTagController {

    private final ManageTagsUseCase manageTagsUseCase;

    public DocumentTagController(ManageTagsUseCase manageTagsUseCase) {
        this.manageTagsUseCase = manageTagsUseCase;
    }

    @Operation(
            summary = "Crear tag",
            description = "Crea un nuevo tag/placeholder. Tipos: 1=STATIC, 2=SQL, 3=IMAGE, 4=PDF"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Tag creado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Tag duplicado")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<TagResult>> create(@Valid @RequestBody CreateTagRequest request) {
        log.debug("POST /tags - Creating tag [customerId={}, tag={}, typeId={}]",
                request.customerId(), request.tag(), request.typeId());

        CreateTagCommand command = new CreateTagCommand(
                request.customerId(),
                request.typeId(),
                request.tag(),
                request.value(),
                request.defaultValue(),
                request.description(),
                "system"
        );

        TagResult result = manageTagsUseCase.create(command);
        log.info("POST /tags - Tag created [id={}]", result.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @Operation(summary = "Actualizar tag", description = "Actualiza el valor y descripción de un tag")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tag actualizado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tag no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResult>> update(
            @Parameter(description = "ID del tag") @PathVariable Long id,
            @Valid @RequestBody UpdateTagRequest request) {
        log.debug("PUT /tags/{} - Updating tag", id);

        UpdateTagCommand command = new UpdateTagCommand(
                request.value(),
                request.defaultValue(),
                request.description(),
                "system"
        );

        TagResult result = manageTagsUseCase.update(id, command);
        log.info("PUT /tags/{} - Tag updated", id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Eliminar tag", description = "Elimina un tag (soft delete)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tag eliminado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tag no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "ID del tag") @PathVariable Long id) {
        log.debug("DELETE /tags/{} - Deleting tag", id);
        manageTagsUseCase.delete(id);
        log.info("DELETE /tags/{} - Tag deleted", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Tag deleted successfully"));
    }

    @Operation(summary = "Obtener tag por ID", description = "Obtiene los datos de un tag específico")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tag encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tag no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResult>> findById(
            @Parameter(description = "ID del tag") @PathVariable Long id) {
        log.debug("GET /tags/{} - Finding tag", id);
        TagResult result = manageTagsUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(
            summary = "Listar tags por cliente",
            description = "Obtiene los tags de un cliente, opcionalmente filtrados por tipo"
    )
    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResult>>> findByCustomerId(
            @Parameter(description = "ID del cliente") @RequestParam Long customerId,
            @Parameter(description = "Tipo de tag: 1=STATIC, 2=SQL, 3=IMAGE, 4=PDF") @RequestParam(required = false) Short typeId) {
        log.debug("GET /tags - Finding tags [customerId={}, typeId={}]", customerId, typeId);

        List<TagResult> results;
        if (typeId != null) {
            results = manageTagsUseCase.findByCustomerIdAndTypeId(customerId, typeId);
        } else {
            results = manageTagsUseCase.findByCustomerId(customerId);
        }

        log.debug("GET /tags - Found {} tags", results.size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }
}
