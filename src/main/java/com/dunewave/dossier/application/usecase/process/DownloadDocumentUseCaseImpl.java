package com.dunewave.dossier.application.usecase.process;

import com.dunewave.dossier.domain.exception.EntityNotFoundException;
import com.dunewave.dossier.domain.exception.InvalidOperationException;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessedFile;
import com.dunewave.dossier.application.port.in.process.DownloadDocumentUseCase;
import com.dunewave.dossier.domain.port.out.persistence.DocumentProcessRepository;
import com.dunewave.dossier.domain.port.out.persistence.ProcessedFileRepository;
import com.dunewave.dossier.domain.port.out.storage.FileStoragePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class DownloadDocumentUseCaseImpl implements DownloadDocumentUseCase {

    private final DocumentProcessRepository processRepository;
    private final ProcessedFileRepository fileRepository;
    private final FileStoragePort fileStoragePort;

    public DownloadDocumentUseCaseImpl(DocumentProcessRepository processRepository,
                                        ProcessedFileRepository fileRepository,
                                        FileStoragePort fileStoragePort) {
        this.processRepository = processRepository;
        this.fileRepository = fileRepository;
        this.fileStoragePort = fileStoragePort;
    }

    @Override
    public String getDownloadUrl(Long processId) {
        log.info("Getting download URL for process [processId={}]", processId);

        DocumentProcess process = processRepository.findById(processId)
                .orElseThrow(() -> new EntityNotFoundException("DocumentProcess", processId));

        if (!process.isCompleted()) {
            log.warn("Download URL request failed - process not completed [processId={}, status={}]",
                    processId, process.getStatus());
            throw new InvalidOperationException("Process is not completed. Current status: " + process.getStatus());
        }

        String storageKey = process.getResultStorageKey();
        if (storageKey == null || storageKey.isBlank()) {
            log.warn("Download URL request failed - no result file [processId={}]", processId);
            throw new InvalidOperationException("Process does not have a result file");
        }

        String downloadUrl = fileStoragePort.getDownloadUrl(storageKey);
        log.info("Download URL generated for process [processId={}, storageKey={}]", processId, storageKey);
        return downloadUrl;
    }

    @Override
    public String getProcessedFileDownloadUrl(Long fileId) {
        log.debug("Getting download URL for processed file [fileId={}]", fileId);

        ProcessedFile file = fileRepository.findById(fileId)
                .orElseThrow(() -> new EntityNotFoundException("ProcessedFile", fileId));

        String storageKey = file.getStorageKey();
        if (storageKey == null || storageKey.isBlank()) {
            log.warn("Download URL request failed - invalid storage key [fileId={}]", fileId);
            throw new InvalidOperationException("Processed file does not have a valid storage key");
        }

        String downloadUrl = fileStoragePort.getDownloadUrl(storageKey);
        log.debug("Download URL generated for processed file [fileId={}, storageKey={}]", fileId, storageKey);
        return downloadUrl;
    }
}
