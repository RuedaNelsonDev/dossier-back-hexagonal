package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.command.CreateProcessCommand;
import com.dunewave.dossier.application.dto.result.ProcessResult;
import com.dunewave.dossier.domain.model.common.PageRequest;
import com.dunewave.dossier.domain.model.common.PageResult;
import com.dunewave.dossier.application.port.in.process.CreateDocumentProcessUseCase;
import com.dunewave.dossier.application.port.in.process.DownloadDocumentUseCase;
import com.dunewave.dossier.infrastructure.adapter.in.dto.request.CreateProcessRequest;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/processes")
public class DocumentProcessController {

    private final CreateDocumentProcessUseCase createDocumentProcessUseCase;
    private final DownloadDocumentUseCase downloadDocumentUseCase;

    public DocumentProcessController(CreateDocumentProcessUseCase createDocumentProcessUseCase,
                                      DownloadDocumentUseCase downloadDocumentUseCase) {
        this.createDocumentProcessUseCase = createDocumentProcessUseCase;
        this.downloadDocumentUseCase = downloadDocumentUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProcessResult>> create(
            @Valid @RequestBody CreateProcessRequest request) {
        log.debug("POST /processes - Creating process [customerId={}, templateId={}, userId={}]",
                request.customerId(), request.templateId(), request.userId());

        CreateProcessCommand command = new CreateProcessCommand(
                request.customerId(),
                request.templateId(),
                request.userId(),
                request.tagOverrides(),
                "system"
        );

        ProcessResult result = createDocumentProcessUseCase.create(command);
        log.info("POST /processes - Process created [id={}, status={}]", result.id(), result.status());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProcessResult>> findById(@PathVariable Long id) {
        log.debug("GET /processes/{} - Finding process", id);
        ProcessResult result = createDocumentProcessUseCase.findById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<ProcessResult>>> findByCustomerId(
            @RequestParam Long customerId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("GET /processes - Finding processes [customerId={}, page={}, size={}]",
                customerId, pageable.getPageNumber(), pageable.getPageSize());

        PageRequest pageRequest = toPageRequest(pageable);
        PageResult<ProcessResult> results = createDocumentProcessUseCase.findByCustomerId(customerId, pageRequest);
        log.debug("GET /processes - Found {} processes [totalElements={}]",
                results.content().size(), results.totalElements());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<PageResult<ProcessResult>>> findByStatus(
            @PathVariable String status,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("GET /processes/status/{} - Finding processes by status", status);

        PageRequest pageRequest = toPageRequest(pageable);
        PageResult<ProcessResult> results = createDocumentProcessUseCase.findByStatus(status, pageRequest);
        log.debug("GET /processes/status/{} - Found {} processes", status, results.content().size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/{id}/download-url")
    public ResponseEntity<ApiResponse<Map<String, String>>> getDownloadUrl(@PathVariable Long id) {
        log.debug("GET /processes/{}/download-url - Getting download URL", id);
        String downloadUrl = downloadDocumentUseCase.getDownloadUrl(id);
        log.info("GET /processes/{}/download-url - Download URL generated", id);
        return ResponseEntity.ok(ApiResponse.success(Map.of("downloadUrl", downloadUrl)));
    }

    private PageRequest toPageRequest(Pageable pageable) {
        String sortBy = null;
        boolean ascending = true;

        if (pageable.getSort().isSorted()) {
            var order = pageable.getSort().iterator().next();
            sortBy = order.getProperty();
            ascending = order.isAscending();
        }

        return new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), sortBy, ascending);
    }
}
