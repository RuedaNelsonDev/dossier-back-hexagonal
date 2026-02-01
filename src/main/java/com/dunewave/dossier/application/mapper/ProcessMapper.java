package com.dunewave.dossier.application.mapper;

import com.dunewave.dossier.application.dto.result.ProcessResult;
import com.dunewave.dossier.application.dto.result.ProcessedFileResult;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessedFile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProcessMapper {

    public ProcessResult toResult(DocumentProcess process) {
        if (process == null) {
            return null;
        }

        return new ProcessResult(
                process.getId(),
                process.getCustomer() != null ? process.getCustomer().getId() : null,
                process.getCustomer() != null ? process.getCustomer().getName() : null,
                process.getTemplate() != null ? process.getTemplate().getId() : null,
                process.getTemplate() != null ? process.getTemplate().getName() : null,
                process.getUser() != null ? process.getUser().getId() : null,
                process.getUser() != null ? process.getUser().getFullName() : null,
                process.getStatus() != null ? process.getStatus().name() : null,
                process.getErrorMessage(),
                process.getStorageLocation() != null ? process.getStorageLocation().name() : null,
                process.getCreatedAt(),
                process.getStartedAt(),
                process.getProcessedAt(),
                process.getProcessingTimeMs()
        );
    }

    public ProcessedFileResult toFileResult(ProcessedFile file) {
        if (file == null) {
            return null;
        }

        return new ProcessedFileResult(
                file.getId(),
                file.getProcess() != null ? file.getProcess().getId() : null,
                file.getFileName(),
                file.getFileSize(),
                file.getContentType(),
                file.getStorageLocation() != null ? file.getStorageLocation().name() : null,
                file.getPageNumber()
        );
    }

    public List<ProcessedFileResult> toFileResultList(List<ProcessedFile> files) {
        if (files == null) {
            return List.of();
        }
        return files.stream()
                .map(this::toFileResult)
                .collect(Collectors.toList());
    }
}
