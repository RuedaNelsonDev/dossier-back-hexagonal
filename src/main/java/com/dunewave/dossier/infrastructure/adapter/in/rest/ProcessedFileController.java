package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.application.dto.result.ProcessedFileResult;
import com.dunewave.dossier.application.mapper.ProcessMapper;
import com.dunewave.dossier.application.port.in.process.DownloadDocumentUseCase;
import com.dunewave.dossier.domain.port.out.persistence.ProcessedFileRepository;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/processed-files")
@Tag(name = "Processed Files", description = "Archivos procesados/generados")
public class ProcessedFileController {

    private final ProcessedFileRepository processedFileRepository;
    private final DownloadDocumentUseCase downloadDocumentUseCase;
    private final ProcessMapper processMapper;

    public ProcessedFileController(ProcessedFileRepository processedFileRepository,
                                    DownloadDocumentUseCase downloadDocumentUseCase,
                                    ProcessMapper processMapper) {
        this.processedFileRepository = processedFileRepository;
        this.downloadDocumentUseCase = downloadDocumentUseCase;
        this.processMapper = processMapper;
    }

    @Operation(
            summary = "Listar archivos por proceso",
            description = "Obtiene todos los archivos generados por un proceso"
    )
    @GetMapping("/process/{processId}")
    public ResponseEntity<ApiResponse<List<ProcessedFileResult>>> findByProcessId(
            @Parameter(description = "ID del proceso") @PathVariable Long processId) {
        log.debug("GET /processed-files/process/{} - Finding processed files", processId);

        List<ProcessedFileResult> results = processedFileRepository.findByProcessId(processId)
                .stream()
                .map(processMapper::toFileResult)
                .toList();

        log.debug("GET /processed-files/process/{} - Found {} files", processId, results.size());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @Operation(
            summary = "Obtener URL de descarga",
            description = "Genera una URL pre-firmada para descargar un archivo procesado"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "URL generada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Archivo no encontrado")
    })
    @GetMapping("/{id}/download-url")
    public ResponseEntity<ApiResponse<Map<String, String>>> getDownloadUrl(
            @Parameter(description = "ID del archivo procesado") @PathVariable Long id) {
        log.debug("GET /processed-files/{}/download-url - Getting download URL", id);
        String downloadUrl = downloadDocumentUseCase.getProcessedFileDownloadUrl(id);
        log.debug("GET /processed-files/{}/download-url - Download URL generated", id);
        return ResponseEntity.ok(ApiResponse.success(Map.of("downloadUrl", downloadUrl)));
    }
}
