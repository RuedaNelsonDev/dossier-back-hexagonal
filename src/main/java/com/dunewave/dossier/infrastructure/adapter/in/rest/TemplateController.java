package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.*;
import com.dunewave.dossier.application.dto.result.TemplateResult;
import com.dunewave.dossier.application.dto.result.UploadUrlResult;
import com.dunewave.dossier.application.port.in.document.ManageTemplatesUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.*;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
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
public class TemplateController {

    private final ManageTemplatesUseCase manageTemplatesUseCase;

    public TemplateController(ManageTemplatesUseCase manageTemplatesUseCase) {
        this.manageTemplatesUseCase = manageTemplatesUseCase;
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TemplateResult>> update(
            @PathVariable Long id,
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

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        log.debug("DELETE /templates/{} - Deleting template", id);
        manageTemplatesUseCase.delete(id);
        log.info("DELETE /templates/{} - Template deleted", id);
        return ResponseEntity.ok(ApiResponse.success(null, "Template deleted successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TemplateResult>> findById(@PathVariable Long id) {
        log.debug("GET /templates/{} - Finding template", id);
        TemplateResult result = manageTemplatesUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TemplateResult>>> findByCustomerId(
            @RequestParam Long customerId) {
        log.debug("GET /templates - Finding templates [customerId={}]", customerId);

        List<TemplateResult> results = manageTemplatesUseCase.findByCustomerId(customerId);
        log.debug("GET /templates - Found {} templates", results.size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @PostMapping("/{id}/upload-url")
    public ResponseEntity<ApiResponse<UploadUrlResult>> generateUploadUrl(
            @PathVariable Long id,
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

    @PostMapping("/{id}/confirm-upload")
    public ResponseEntity<ApiResponse<Void>> confirmUpload(
            @PathVariable Long id,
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

    @GetMapping("/{id}/download-url")
    public ResponseEntity<ApiResponse<Map<String, String>>> getDownloadUrl(@PathVariable Long id) {
        log.debug("GET /templates/{}/download-url - Getting download URL", id);
        String downloadUrl = manageTemplatesUseCase.getDownloadUrl(id);
        log.debug("GET /templates/{}/download-url - Download URL generated", id);
        return ResponseEntity.ok(ApiResponse.success(Map.of("downloadUrl", downloadUrl)));
    }
}
