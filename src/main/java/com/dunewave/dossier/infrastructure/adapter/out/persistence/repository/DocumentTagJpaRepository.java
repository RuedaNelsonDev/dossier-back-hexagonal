package com.dunewave.dossier.infrastructure.adapter.out.persistence.repository;

import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.DocumentTagJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentTagJpaRepository extends JpaRepository<DocumentTagJpaEntity, Long> {

    List<DocumentTagJpaEntity> findByCustomerIdAndActiveTrue(Long customerId);

    List<DocumentTagJpaEntity> findByCustomerIdAndTypeIdAndActiveTrue(Long customerId, Short typeId);

    boolean existsByTagAndCustomerId(String tag, Long customerId);
}
