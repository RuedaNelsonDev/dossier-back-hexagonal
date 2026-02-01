package com.dunewave.dossier.application.port.in.process;

public interface DownloadDocumentUseCase {

    String getDownloadUrl(Long processId);

    String getProcessedFileDownloadUrl(Long fileId);
}
