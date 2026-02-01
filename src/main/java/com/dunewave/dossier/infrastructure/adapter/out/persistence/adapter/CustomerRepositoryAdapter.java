package com.dunewave.dossier.infrastructure.adapter.out.persistence.adapter;

import com.dunewave.dossier.domain.model.customer.Customer;
import com.dunewave.dossier.domain.port.out.persistence.CustomerRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.CustomerJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper.JpaEntityMapper;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;
    private final JpaEntityMapper mapper;

    public CustomerRepositoryAdapter(CustomerJpaRepository jpaRepository, JpaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Customer save(Customer customer) {
        log.debug("Saving customer to database [id={}]", customer.getId());
        CustomerJpaEntity entity = mapper.toEntity(customer);
        CustomerJpaEntity saved = jpaRepository.save(entity);
        log.debug("Customer saved [id={}, generatedId={}]", customer.getId(), saved.getId());
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        log.debug("Finding customer by id [id={}]", id);
        Optional<Customer> result = jpaRepository.findById(id).map(mapper::toDomain);
        log.debug("Customer findById result [id={}, found={}]", id, result.isPresent());
        return result;
    }

    @Override
    public List<Customer> findAll() {
        log.debug("Finding all active customers");
        List<Customer> customers = jpaRepository.findByActiveTrue().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
        log.debug("Found {} active customers", customers.size());
        return customers;
    }

    @Override
    public boolean existsById(Long id) {
        log.debug("Checking if customer exists [id={}]", id);
        boolean exists = jpaRepository.existsById(id);
        log.debug("Customer exists check [id={}, exists={}]", id, exists);
        return exists;
    }

    @Override
    public boolean existsByIdentification(String identification) {
        log.debug("Checking if customer exists by identification [identification={}]", identification);
        boolean exists = jpaRepository.existsByIdentification(identification);
        log.debug("Customer exists by identification [identification={}, exists={}]", identification, exists);
        return exists;
    }

    @Override
    public void delete(Customer customer) {
        log.debug("Deleting customer [id={}]", customer.getId());
        CustomerJpaEntity entity = mapper.toEntity(customer);
        jpaRepository.delete(entity);
        log.debug("Customer deleted [id={}]", customer.getId());
    }
}
