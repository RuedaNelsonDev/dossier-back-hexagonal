package com.dunewave.dossier.application.port.in.document;

import com.dunewave.dossier.application.dto.command.CreateTagCommand;
import com.dunewave.dossier.application.dto.command.UpdateTagCommand;
import com.dunewave.dossier.application.dto.result.TagResult;

import java.util.List;

public interface ManageTagsUseCase {

    TagResult create(CreateTagCommand command);

    TagResult update(Long id, UpdateTagCommand command);

    void delete(Long id);

    TagResult findById(Long id);

    List<TagResult> findByCustomerId(Long customerId);

    List<TagResult> findByCustomerIdAndTypeId(Long customerId, Short typeId);
}
