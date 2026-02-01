package com.dunewave.dossier.infrastructure.adapter.out.persistence.adapter;

import com.dunewave.dossier.domain.model.document.Template;
import com.dunewave.dossier.domain.port.out.persistence.TemplateRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.CustomerJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.TemplateJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper.JpaEntityMapper;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.TemplateJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class TemplateRepositoryAdapter implements TemplateRepository {

    private final TemplateJpaRepository jpaRepository;
    private final CustomerJpaRepository customerJpaRepository;
    private final JpaEntityMapper mapper;

    public TemplateRepositoryAdapter(TemplateJpaRepository jpaRepository,
                                      CustomerJpaRepository customerJpaRepository,
                                      JpaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.customerJpaRepository = customerJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Template save(Template template) {
        log.debug("Saving template to database [id={}, customerId={}]", template.getId(), template.getCustomer().getId());
        CustomerJpaEntity customerEntity = customerJpaRepository
                .findById(template.getCustomer().getId())
                .orElseThrow(() -> new IllegalStateException("Customer not found"));

        TemplateJpaEntity entity = mapper.toEntity(template, customerEntity);
        TemplateJpaEntity saved = jpaRepository.save(entity);
        log.debug("Template saved [id={}, generatedId={}]", template.getId(), saved.getId());
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Template> findById(Long id) {
        log.debug("Finding template by id [id={}]", id);
        Optional<Template> result = jpaRepository.findById(id).map(mapper::toDomain);
        log.debug("Template findById result [id={}, found={}]", id, result.isPresent());
        return result;
    }

    @Override
    public List<Template> findByCustomerId(Long customerId) {
        log.debug("Finding templates by customerId [customerId={}]", customerId);
        List<Template> templates = jpaRepository.findByCustomerIdAndActiveTrue(customerId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
        log.debug("Found {} templates for customer [customerId={}]", templates.size(), customerId);
        return templates;
    }

    @Override
    public boolean existsByNameAndCustomerId(String name, Long customerId) {
        log.debug("Checking if template exists [name={}, customerId={}]", name, customerId);
        boolean exists = jpaRepository.existsByNameAndCustomerId(name, customerId);
        log.debug("Template exists check [name={}, customerId={}, exists={}]", name, customerId, exists);
        return exists;
    }

    @Override
    public void delete(Template template) {
        log.debug("Deleting template [id={}]", template.getId());
        jpaRepository.deleteById(template.getId());
        log.debug("Template deleted [id={}]", template.getId());
    }
}
