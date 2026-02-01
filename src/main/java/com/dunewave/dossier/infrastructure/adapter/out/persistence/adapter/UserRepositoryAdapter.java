package com.dunewave.dossier.infrastructure.adapter.out.persistence.adapter;

import com.dunewave.dossier.domain.model.user.User;
import com.dunewave.dossier.domain.port.out.persistence.UserRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper.JpaEntityMapper;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final JpaEntityMapper mapper;

    public UserRepositoryAdapter(UserJpaRepository jpaRepository, JpaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        log.debug("User save operation not implemented");
        throw new UnsupportedOperationException("User save not implemented yet");
    }

    @Override
    public Optional<User> findById(Long id) {
        log.debug("Finding user by id [id={}]", id);
        Optional<User> result = jpaRepository.findById(id).map(mapper::toDomain);
        log.debug("User findById result [id={}, found={}]", id, result.isPresent());
        return result;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        log.debug("Finding user by username [username={}]", username);
        Optional<User> result = jpaRepository.findByUsername(username).map(mapper::toDomain);
        log.debug("User findByUsername result [username={}, found={}]", username, result.isPresent());
        return result;
    }

    @Override
    public boolean existsById(Long id) {
        log.debug("Checking if user exists [id={}]", id);
        boolean exists = jpaRepository.existsById(id);
        log.debug("User exists check [id={}, exists={}]", id, exists);
        return exists;
    }
}
