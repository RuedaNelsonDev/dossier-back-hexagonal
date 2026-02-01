package com.dunewave.dossier.domain.port.out.persistence;

import com.dunewave.dossier.domain.model.common.PageRequest;
import com.dunewave.dossier.domain.model.common.PageResult;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessStatus;

import java.util.Optional;

public interface DocumentProcessRepository {

    DocumentProcess save(DocumentProcess process);

    Optional<DocumentProcess> findById(Long id);

    Optional<DocumentProcess> findOldestByStatus(ProcessStatus status);

    PageResult<DocumentProcess> findByCustomerId(Long customerId, PageRequest pageRequest);

    PageResult<DocumentProcess> findByStatus(ProcessStatus status, PageRequest pageRequest);
}
