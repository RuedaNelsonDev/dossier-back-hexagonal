package com.dunewave.dossier.domain.port.out.persistence;

import com.dunewave.dossier.domain.model.process.ProcessedFile;

import java.util.List;
import java.util.Optional;

public interface ProcessedFileRepository {

    ProcessedFile save(ProcessedFile file);

    List<ProcessedFile> saveAll(List<ProcessedFile> files);

    Optional<ProcessedFile> findById(Long id);

    List<ProcessedFile> findByProcessId(Long processId);
}
