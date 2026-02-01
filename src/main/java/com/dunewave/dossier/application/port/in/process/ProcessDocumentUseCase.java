package com.dunewave.dossier.application.port.in.process;

import com.dunewave.dossier.application.dto.result.ProcessingResult;
import com.dunewave.dossier.domain.model.process.DocumentProcess;

public interface ProcessDocumentUseCase {

    ProcessingResult process(DocumentProcess process);
}
