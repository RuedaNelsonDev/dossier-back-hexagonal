package com.dunewave.dossier.infrastructure.adapter.out.persistence.repository;

import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.TagCustomizationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagCustomizationJpaRepository extends JpaRepository<TagCustomizationJpaEntity, Long> {

    List<TagCustomizationJpaEntity> findByTemplateIdAndActiveTrue(Long templateId);

    boolean existsByTemplateIdAndTagId(Long templateId, Long tagId);
}
