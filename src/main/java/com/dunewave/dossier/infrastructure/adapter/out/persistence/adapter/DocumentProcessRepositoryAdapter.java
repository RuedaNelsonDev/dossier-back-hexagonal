package com.dunewave.dossier.infrastructure.adapter.out.persistence.adapter;

import com.dunewave.dossier.domain.model.common.PageRequest;
import com.dunewave.dossier.domain.model.common.PageResult;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessStatus;
import com.dunewave.dossier.domain.port.out.persistence.DocumentProcessRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.CustomerJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.DocumentProcessJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.TemplateJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.UserJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper.JpaEntityMapper;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.DocumentProcessJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.TemplateJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DocumentProcessRepositoryAdapter implements DocumentProcessRepository {

    private final DocumentProcessJpaRepository jpaRepository;
    private final CustomerJpaRepository customerJpaRepository;
    private final TemplateJpaRepository templateJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final JpaEntityMapper mapper;

    public DocumentProcessRepositoryAdapter(DocumentProcessJpaRepository jpaRepository,
                                             CustomerJpaRepository customerJpaRepository,
                                             TemplateJpaRepository templateJpaRepository,
                                             UserJpaRepository userJpaRepository,
                                             JpaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.customerJpaRepository = customerJpaRepository;
        this.templateJpaRepository = templateJpaRepository;
        this.userJpaRepository = userJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public DocumentProcess save(DocumentProcess process) {
        log.debug("Saving process to database [id={}, customerId={}, templateId={}]",
                process.getId(), process.getCustomer().getId(), process.getTemplate().getId());

        CustomerJpaEntity customerEntity = customerJpaRepository
                .findById(process.getCustomer().getId())
                .orElseThrow(() -> new IllegalStateException("Customer not found"));

        TemplateJpaEntity templateEntity = templateJpaRepository
                .findById(process.getTemplate().getId())
                .orElseThrow(() -> new IllegalStateException("Template not found"));

        UserJpaEntity userEntity = userJpaRepository
                .findById(process.getUser().getId())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        DocumentProcessJpaEntity entity = mapper.toEntity(process, customerEntity, templateEntity, userEntity);
        DocumentProcessJpaEntity saved = jpaRepository.save(entity);
        log.debug("Process saved [id={}, generatedId={}, status={}]", process.getId(), saved.getId(), saved.getStatus());
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<DocumentProcess> findById(Long id) {
        log.debug("Finding process by id [id={}]", id);
        Optional<DocumentProcess> result = jpaRepository.findById(id).map(mapper::toDomain);
        log.debug("Process findById result [id={}, found={}]", id, result.isPresent());
        return result;
    }

    @Override
    public Optional<DocumentProcess> findOldestByStatus(ProcessStatus status) {
        log.debug("Finding oldest process by status [status={}]", status);
        Optional<DocumentProcess> result = jpaRepository.findOldestByStatus(status.name()).map(mapper::toDomain);
        log.debug("Oldest process by status result [status={}, found={}]", status, result.isPresent());
        return result;
    }

    @Override
    public PageResult<DocumentProcess> findByCustomerId(Long customerId, PageRequest pageRequest) {
        log.debug("Finding processes by customerId [customerId={}, page={}, size={}]",
                customerId, pageRequest.page(), pageRequest.size());
        Pageable pageable = toSpringPageable(pageRequest);
        Page<DocumentProcessJpaEntity> page = jpaRepository.findByCustomerId(customerId, pageable);
        log.debug("Found {} processes for customer [customerId={}, totalElements={}]",
                page.getContent().size(), customerId, page.getTotalElements());
        return toPageResult(page);
    }

    @Override
    public PageResult<DocumentProcess> findByStatus(ProcessStatus status, PageRequest pageRequest) {
        log.debug("Finding processes by status [status={}, page={}, size={}]",
                status, pageRequest.page(), pageRequest.size());
        Pageable pageable = toSpringPageable(pageRequest);
        Page<DocumentProcessJpaEntity> page = jpaRepository.findByStatus(status.name(), pageable);
        log.debug("Found {} processes with status [status={}, totalElements={}]",
                page.getContent().size(), status, page.getTotalElements());
        return toPageResult(page);
    }

    private Pageable toSpringPageable(PageRequest pageRequest) {
        if (pageRequest.sortBy() != null && !pageRequest.sortBy().isBlank()) {
            Sort sort = pageRequest.ascending()
                    ? Sort.by(pageRequest.sortBy()).ascending()
                    : Sort.by(pageRequest.sortBy()).descending();
            return org.springframework.data.domain.PageRequest.of(pageRequest.page(), pageRequest.size(), sort);
        }
        return org.springframework.data.domain.PageRequest.of(pageRequest.page(), pageRequest.size());
    }

    private PageResult<DocumentProcess> toPageResult(Page<DocumentProcessJpaEntity> page) {
        return PageResult.of(
                page.getContent().stream()
                        .map(mapper::toDomain)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements()
        );
    }
}
