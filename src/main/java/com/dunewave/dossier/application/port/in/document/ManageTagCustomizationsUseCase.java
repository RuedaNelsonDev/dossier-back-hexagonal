package com.dunewave.dossier.application.port.in.document;

import com.dunewave.dossier.application.dto.command.CreateTagCustomizationCommand;
import com.dunewave.dossier.application.dto.command.UpdateTagCustomizationCommand;
import com.dunewave.dossier.application.dto.result.TagCustomizationResult;

import java.util.List;

public interface ManageTagCustomizationsUseCase {

    TagCustomizationResult create(CreateTagCustomizationCommand command);

    TagCustomizationResult update(Long id, UpdateTagCustomizationCommand command);

    void delete(Long id);

    TagCustomizationResult findById(Long id);

    List<TagCustomizationResult> findByTemplateId(Long templateId);
}
