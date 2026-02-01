package com.dunewave.dossier.infrastructure.adapter.out.persistence.repository;

import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.ProcessedFileJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessedFileJpaRepository extends JpaRepository<ProcessedFileJpaEntity, Long> {

    List<ProcessedFileJpaEntity> findByProcessId(Long processId);
}
