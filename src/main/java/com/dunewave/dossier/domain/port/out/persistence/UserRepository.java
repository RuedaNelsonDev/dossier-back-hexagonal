package com.dunewave.dossier.domain.port.out.persistence;

import com.dunewave.dossier.domain.model.user.User;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    boolean existsById(Long id);
}
