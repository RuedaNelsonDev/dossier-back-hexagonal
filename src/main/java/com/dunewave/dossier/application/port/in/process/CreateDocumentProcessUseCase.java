package com.dunewave.dossier.application.port.in.process;

import com.dunewave.dossier.application.dto.command.CreateProcessCommand;
import com.dunewave.dossier.application.dto.command.UpdateProcessStatusCommand;
import com.dunewave.dossier.application.dto.result.ProcessResult;
import com.dunewave.dossier.domain.model.common.PageRequest;
import com.dunewave.dossier.domain.model.common.PageResult;

public interface CreateDocumentProcessUseCase {

    ProcessResult create(CreateProcessCommand command);

    ProcessResult updateStatus(Long id, UpdateProcessStatusCommand command);

    ProcessResult findById(Long id);

    PageResult<ProcessResult> findByCustomerId(Long customerId, PageRequest pageRequest);

    PageResult<ProcessResult> findByStatus(String status, PageRequest pageRequest);
}
