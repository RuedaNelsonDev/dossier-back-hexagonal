package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.CreateTagCommand;
import com.dunewave.dossier.application.dto.command.UpdateTagCommand;
import com.dunewave.dossier.application.dto.result.TagResult;
import com.dunewave.dossier.application.port.in.document.ManageTagsUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.CreateTagRequest;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.UpdateTagRequest;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/tags")
public class DocumentTagController {

    private final ManageTagsUseCase manageTagsUseCase;

    public DocumentTagController(ManageTagsUseCase manageTagsUseCase) {
        this.manageTagsUseCase = manageTagsUseCase;
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResult>> update(
            @PathVariable Long id,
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

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        log.debug("DELETE /tags/{} - Deleting tag", id);
        manageTagsUseCase.delete(id);
        log.info("DELETE /tags/{} - Tag deleted", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Tag deleted successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResult>> findById(@PathVariable Long id) {
        log.debug("GET /tags/{} - Finding tag", id);
        TagResult result = manageTagsUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResult>>> findByCustomerId(
            @RequestParam Long customerId,
            @RequestParam(required = false) Short typeId) {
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
