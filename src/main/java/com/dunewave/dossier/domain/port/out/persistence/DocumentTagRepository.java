package com.dunewave.dossier.domain.port.out.persistence;

import com.dunewave.dossier.domain.model.document.DocumentTag;

import java.util.List;
import java.util.Optional;

public interface DocumentTagRepository {

    DocumentTag save(DocumentTag tag);

    Optional<DocumentTag> findById(Long id);

    List<DocumentTag> findByCustomerId(Long customerId);

    List<DocumentTag> findByCustomerIdAndTypeId(Long customerId, Short typeId);

    boolean existsByTagAndCustomerId(String tag, Long customerId);

    void delete(DocumentTag tag);
}
