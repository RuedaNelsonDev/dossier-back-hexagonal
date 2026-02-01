package com.dunewave.dossier.infrastructure.adapter.out.persistence.adapter;

import com.dunewave.dossier.domain.model.document.DocumentTag;
import com.dunewave.dossier.domain.port.out.persistence.DocumentTagRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.CustomerJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.DocumentTagJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper.JpaEntityMapper;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.DocumentTagJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DocumentTagRepositoryAdapter implements DocumentTagRepository {

    private final DocumentTagJpaRepository jpaRepository;
    private final CustomerJpaRepository customerJpaRepository;
    private final JpaEntityMapper mapper;

    public DocumentTagRepositoryAdapter(DocumentTagJpaRepository jpaRepository,
                                         CustomerJpaRepository customerJpaRepository,
                                         JpaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.customerJpaRepository = customerJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public DocumentTag save(DocumentTag tag) {
        log.debug("Saving tag to database [id={}, customerId={}]", tag.getId(), tag.getCustomer().getId());
        CustomerJpaEntity customerEntity = customerJpaRepository
                .findById(tag.getCustomer().getId())
                .orElseThrow(() -> new IllegalStateException("Customer not found"));

        DocumentTagJpaEntity entity = mapper.toEntity(tag, customerEntity);
        DocumentTagJpaEntity saved = jpaRepository.save(entity);
        log.debug("Tag saved [id={}, generatedId={}]", tag.getId(), saved.getId());
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<DocumentTag> findById(Long id) {
        log.debug("Finding tag by id [id={}]", id);
        Optional<DocumentTag> result = jpaRepository.findById(id).map(mapper::toDomain);
        log.debug("Tag findById result [id={}, found={}]", id, result.isPresent());
        return result;
    }

    @Override
    public List<DocumentTag> findByCustomerId(Long customerId) {
        log.debug("Finding tags by customerId [customerId={}]", customerId);
        List<DocumentTag> tags = jpaRepository.findByCustomerIdAndActiveTrue(customerId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
        log.debug("Found {} tags for customer [customerId={}]", tags.size(), customerId);
        return tags;
    }

    @Override
    public List<DocumentTag> findByCustomerIdAndTypeId(Long customerId, Short typeId) {
        log.debug("Finding tags by customerId and typeId [customerId={}, typeId={}]", customerId, typeId);
        List<DocumentTag> tags = jpaRepository.findByCustomerIdAndTypeIdAndActiveTrue(customerId, typeId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
        log.debug("Found {} tags for customer and type [customerId={}, typeId={}]", tags.size(), customerId, typeId);
        return tags;
    }

    @Override
    public boolean existsByTagAndCustomerId(String tag, Long customerId) {
        log.debug("Checking if tag exists [tag={}, customerId={}]", tag, customerId);
        boolean exists = jpaRepository.existsByTagAndCustomerId(tag, customerId);
        log.debug("Tag exists check [tag={}, customerId={}, exists={}]", tag, customerId, exists);
        return exists;
    }

    @Override
    public void delete(DocumentTag tag) {
        log.debug("Deleting tag [id={}]", tag.getId());
        jpaRepository.deleteById(tag.getId());
        log.debug("Tag deleted [id={}]", tag.getId());
    }
}
