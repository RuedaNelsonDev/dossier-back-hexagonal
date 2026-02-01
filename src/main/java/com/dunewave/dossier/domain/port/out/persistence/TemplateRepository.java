package com.dunewave.dossier.domain.port.out.persistence;

import com.dunewave.dossier.domain.model.document.Template;

import java.util.List;
import java.util.Optional;

public interface TemplateRepository {

    Template save(Template template);

    Optional<Template> findById(Long id);

    List<Template> findByCustomerId(Long customerId);

    boolean existsByNameAndCustomerId(String name, Long customerId);

    void delete(Template template);
}
