package com.dunewave.dossier.infrastructure.adapter.out.persistence.repository;

import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.TemplateJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TemplateJpaRepository extends JpaRepository<TemplateJpaEntity, Long> {

    List<TemplateJpaEntity> findByCustomerIdAndActiveTrue(Long customerId);

    boolean existsByNameAndCustomerId(String name, Long customerId);
}
