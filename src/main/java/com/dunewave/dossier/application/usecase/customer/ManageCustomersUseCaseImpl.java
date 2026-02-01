package com.dunewave.dossier.application.usecase.customer;

import com.dunewave.dossier.application.dto.command.CreateCustomerCommand;
import com.dunewave.dossier.application.dto.command.UpdateCustomerCommand;
import com.dunewave.dossier.application.dto.result.CustomerResult;
import com.dunewave.dossier.domain.exception.DuplicateEntityException;
import com.dunewave.dossier.domain.exception.EntityNotFoundException;
import com.dunewave.dossier.domain.model.customer.Customer;
import com.dunewave.dossier.application.port.in.customer.ManageCustomersUseCase;
import com.dunewave.dossier.domain.port.out.persistence.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class ManageCustomersUseCaseImpl implements ManageCustomersUseCase {

    private final CustomerRepository customerRepository;

    public ManageCustomersUseCaseImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerResult create(CreateCustomerCommand command) {
        log.info("Creating customer [name={}, identification={}]", command.name(), command.identification());

        if (customerRepository.existsByIdentification(command.identification())) {
            log.warn("Customer creation failed - duplicate identification [identification={}]", command.identification());
            throw new DuplicateEntityException("Customer", "identification", command.identification());
        }

        Customer customer = Customer.create(
                command.name(),
                command.identification(),
                command.createdBy()
        );

        customer.validate();
        Customer saved = customerRepository.save(customer);

        log.info("Customer created successfully [id={}, name={}]", saved.getId(), saved.getName());
        return toResult(saved);
    }

    @Override
    public CustomerResult update(Long id, UpdateCustomerCommand command) {
        log.info("Updating customer [id={}, name={}, identification={}]", id, command.name(), command.identification());

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer", id));

        if (!customer.getIdentification().equals(command.identification()) &&
                customerRepository.existsByIdentification(command.identification())) {
            log.warn("Customer update failed - duplicate identification [id={}, identification={}]", id, command.identification());
            throw new DuplicateEntityException("Customer", "identification", command.identification());
        }

        customer.setName(command.name());
        customer.setIdentification(command.identification());
        customer.setAudit(customer.getAudit().withUpdate(command.updatedBy()));

        Customer saved = customerRepository.save(customer);
        log.info("Customer updated successfully [id={}, name={}]", saved.getId(), saved.getName());
        return toResult(saved);
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting customer [id={}]", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer", id));

        customer.deactivate();
        customerRepository.save(customer);
        log.info("Customer deleted successfully [id={}, name={}]", id, customer.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResult findById(Long id) {
        log.debug("Finding customer by id [id={}]", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer", id));

        log.debug("Customer found [id={}, name={}]", customer.getId(), customer.getName());
        return toResult(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResult> findAll() {
        log.debug("Finding all customers");

        List<CustomerResult> results = customerRepository.findAll().stream()
                .map(this::toResult)
                .collect(Collectors.toList());

        log.debug("Found {} customers", results.size());
        return results;
    }

    private CustomerResult toResult(Customer customer) {
        return new CustomerResult(
                customer.getId(),
                customer.getName(),
                customer.getIdentification(),
                customer.isActive(),
                customer.getAudit() != null ? customer.getAudit().createdAt() : null,
                customer.getAudit() != null ? customer.getAudit().updatedAt() : null
        );
    }
}
