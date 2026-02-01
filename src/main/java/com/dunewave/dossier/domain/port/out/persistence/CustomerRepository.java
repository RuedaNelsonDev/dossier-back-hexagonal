package com.dunewave.dossier.domain.port.out.persistence;

import com.dunewave.dossier.domain.model.customer.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findById(Long id);

    List<Customer> findAll();

    boolean existsById(Long id);

    boolean existsByIdentification(String identification);

    void delete(Customer customer);
}
