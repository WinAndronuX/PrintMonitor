package com.winandronux.printmonitor.domain.port.out;

import com.winandronux.printmonitor.domain.model.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByUsername(String username);
    void deleteById(UUID id);
    List<User> findAll();
}
