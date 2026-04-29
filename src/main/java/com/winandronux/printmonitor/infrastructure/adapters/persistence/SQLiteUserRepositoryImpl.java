package com.winandronux.printmonitor.infrastructure.adapters.persistence;

import com.winandronux.printmonitor.domain.model.User;
import com.winandronux.printmonitor.domain.port.out.UserRepository;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.entities.UserEntity;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.repositories.JpaUserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SQLiteUserRepositoryImpl implements UserRepository {

    private final JpaUserRepository jpaUserRepository;

    @Override
    public User save(User user) {
        UserEntity entity = UserEntity.builder()
            .id(user.id())
            .username(user.username())
            .password(user.password())
            .role(user.role())
            .build();
        UserEntity saved = jpaUserRepository.save(entity);
        return mapToDomain(saved);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaUserRepository.findById(id).map(this::mapToDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaUserRepository
            .findByUsername(username)
            .map(this::mapToDomain);
    }

    @Override
    public void deleteById(UUID id) {
        jpaUserRepository.deleteById(id);
    }

    @Override
    public List<User> findAll() {
        return jpaUserRepository
            .findAll()
            .stream()
            .map(this::mapToDomain)
            .collect(Collectors.toList());
    }

    private User mapToDomain(UserEntity entity) {
        return new User(
            entity.getId(),
            entity.getUsername(),
            entity.getPassword(),
            entity.getRole()
        );
    }
}
