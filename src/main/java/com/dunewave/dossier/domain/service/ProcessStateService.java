package com.dunewave.dossier.domain.service;

import com.dunewave.dossier.domain.exception.InvalidOperationException;
import com.dunewave.dossier.domain.model.common.StorageLocation;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProcessStateService {

    public void validateTransition(DocumentProcess process, ProcessStatus newStatus) {
        ProcessStatus currentStatus = process.getStatus();
        log.debug("Validating status transition [processId={}, currentStatus={}, newStatus={}]",
                process.getId(), currentStatus, newStatus);

        boolean validTransition = switch (currentStatus) {
            case NEW -> newStatus == ProcessStatus.PROCESSING || newStatus == ProcessStatus.FAILED;
            case PROCESSING -> newStatus == ProcessStatus.COMPLETED || newStatus == ProcessStatus.FAILED;
            case COMPLETED, FAILED -> false;
        };

        if (!validTransition) {
            log.warn("Invalid status transition [processId={}, from={}, to={}]",
                    process.getId(), currentStatus, newStatus);
            throw new InvalidOperationException(
                    String.format("Cannot transition from %s to %s", currentStatus, newStatus)
            );
        }
        log.debug("Status transition valid [processId={}, from={}, to={}]",
                process.getId(), currentStatus, newStatus);
    }

    public void startProcess(DocumentProcess process) {
        log.debug("Starting process [processId={}]", process.getId());
        validateTransition(process, ProcessStatus.PROCESSING);
        process.start();
        log.debug("Process started [processId={}, status={}]", process.getId(), process.getStatus());
    }

    public void completeProcess(DocumentProcess process, String resultKey, StorageLocation location) {
        log.debug("Completing process [processId={}, resultKey={}, location={}]",
                process.getId(), resultKey, location);
        validateTransition(process, ProcessStatus.COMPLETED);
        process.complete(resultKey, location);
        log.debug("Process completed [processId={}, processingTimeMs={}]",
                process.getId(), process.getProcessingTimeMs());
    }

    public void failProcess(DocumentProcess process, String errorMessage) {
        log.debug("Failing process [processId={}, errorMessage={}]", process.getId(), errorMessage);
        if (process.getStatus() == ProcessStatus.COMPLETED) {
            log.warn("Cannot fail completed process [processId={}]", process.getId());
            throw new InvalidOperationException("Cannot fail a completed process");
        }
        process.fail(errorMessage);
        log.debug("Process failed [processId={}, status={}]", process.getId(), process.getStatus());
    }

    public boolean canRetry(DocumentProcess process) {
        boolean canRetry = process.isFailed();
        log.debug("Checking if process can retry [processId={}, status={}, canRetry={}]",
                process.getId(), process.getStatus(), canRetry);
        return canRetry;
    }

    public void resetForRetry(DocumentProcess process) {
        log.debug("Resetting process for retry [processId={}]", process.getId());
        if (!canRetry(process)) {
            log.warn("Cannot retry non-failed process [processId={}, status={}]",
                    process.getId(), process.getStatus());
            throw new InvalidOperationException("Only failed processes can be retried");
        }
        process.setStatus(ProcessStatus.NEW);
        process.setErrorMessage(null);
        process.setStartedAt(null);
        process.setProcessedAt(null);
        process.setProcessingTimeMs(null);
        log.debug("Process reset for retry [processId={}, status={}]", process.getId(), process.getStatus());
    }
}
