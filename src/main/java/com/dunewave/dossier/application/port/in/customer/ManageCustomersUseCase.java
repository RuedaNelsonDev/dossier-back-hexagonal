package com.dunewave.dossier.application.port.in.customer;

import com.dunewave.dossier.application.dto.command.CreateCustomerCommand;
import com.dunewave.dossier.application.dto.command.UpdateCustomerCommand;
import com.dunewave.dossier.application.dto.result.CustomerResult;

import java.util.List;

public interface ManageCustomersUseCase {

    CustomerResult create(CreateCustomerCommand command);

    CustomerResult update(Long id, UpdateCustomerCommand command);

    void delete(Long id);

    CustomerResult findById(Long id);

    List<CustomerResult> findAll();
}
