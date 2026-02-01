package com.dunewave.dossier.infrastructure.adapter.out.persistence.repository;

import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.DocumentProcessJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentProcessJpaRepository extends JpaRepository<DocumentProcessJpaEntity, Long> {

    Page<DocumentProcessJpaEntity> findByCustomerId(Long customerId, Pageable pageable);

    Page<DocumentProcessJpaEntity> findByStatus(String status, Pageable pageable);

    @Query("SELECT p FROM DocumentProcessJpaEntity p WHERE p.status = :status ORDER BY p.createdAt ASC LIMIT 1")
    Optional<DocumentProcessJpaEntity> findOldestByStatus(@Param("status") String status);
}
