package com.dunewave.dossier.infrastructure.adapter.out.persistence.adapter;

import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessedFile;
import com.dunewave.dossier.domain.port.out.persistence.ProcessedFileRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.DocumentProcessJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.ProcessedFileJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper.JpaEntityMapper;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.DocumentProcessJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.ProcessedFileJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ProcessedFileRepositoryAdapter implements ProcessedFileRepository {

    private final ProcessedFileJpaRepository jpaRepository;
    private final DocumentProcessJpaRepository processJpaRepository;
    private final JpaEntityMapper mapper;

    public ProcessedFileRepositoryAdapter(ProcessedFileJpaRepository jpaRepository,
                                           DocumentProcessJpaRepository processJpaRepository,
                                           JpaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.processJpaRepository = processJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public ProcessedFile save(ProcessedFile file) {
        log.debug("Saving processed file to database [id={}, processId={}]", file.getId(), file.getProcess().getId());

        DocumentProcessJpaEntity processEntity = processJpaRepository
                .findById(file.getProcess().getId())
                .orElseThrow(() -> new IllegalStateException("Process not found"));

        ProcessedFileJpaEntity entity = mapper.toEntity(file, processEntity);
        ProcessedFileJpaEntity saved = jpaRepository.save(entity);

        log.debug("Processed file saved [id={}, generatedId={}]", file.getId(), saved.getId());
        DocumentProcess process = mapper.toDomain(processEntity);
        return mapper.toDomain(saved, process);
    }

    @Override
    public List<ProcessedFile> saveAll(List<ProcessedFile> files) {
        log.debug("Saving {} processed files", files.size());
        List<ProcessedFile> saved = files.stream()
                .map(this::save)
                .collect(Collectors.toList());
        log.debug("Saved {} processed files", saved.size());
        return saved;
    }

    @Override
    public Optional<ProcessedFile> findById(Long id) {
        log.debug("Finding processed file by id [id={}]", id);
        Optional<ProcessedFile> result = jpaRepository.findById(id)
                .map(entity -> {
                    DocumentProcess process = mapper.toDomain(entity.getProcess());
                    return mapper.toDomain(entity, process);
                });
        log.debug("Processed file findById result [id={}, found={}]", id, result.isPresent());
        return result;
    }

    @Override
    public List<ProcessedFile> findByProcessId(Long processId) {
        log.debug("Finding processed files by processId [processId={}]", processId);

        DocumentProcessJpaEntity processEntity = processJpaRepository
                .findById(processId)
                .orElseThrow(() -> new IllegalStateException("Process not found"));

        DocumentProcess process = mapper.toDomain(processEntity);

        List<ProcessedFile> files = jpaRepository.findByProcessId(processId).stream()
                .map(entity -> mapper.toDomain(entity, process))
                .collect(Collectors.toList());
        log.debug("Found {} processed files for process [processId={}]", files.size(), processId);
        return files;
    }
}
