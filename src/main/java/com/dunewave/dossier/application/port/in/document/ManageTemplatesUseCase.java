package com.dunewave.dossier.application.port.in.document;

import com.dunewave.dossier.application.dto.command.ConfirmUploadCommand;
import com.dunewave.dossier.application.dto.command.CreateTemplateCommand;
import com.dunewave.dossier.application.dto.command.FileUploadCommand;
import com.dunewave.dossier.application.dto.command.UpdateTemplateCommand;
import com.dunewave.dossier.application.dto.result.TemplateResult;
import com.dunewave.dossier.application.dto.result.UploadUrlResult;

import java.util.List;

public interface ManageTemplatesUseCase {

    TemplateResult create(CreateTemplateCommand command);

    TemplateResult update(Long id, UpdateTemplateCommand command);

    void delete(Long id);

    TemplateResult findById(Long id);

    List<TemplateResult> findByCustomerId(Long customerId);

    UploadUrlResult generateUploadUrls(Long id, FileUploadCommand command);

    void confirmFileUpload(Long id, ConfirmUploadCommand command);

    String getDownloadUrl(Long id);
}
