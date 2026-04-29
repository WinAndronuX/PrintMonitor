package com.winandronux.printmonitor.application;

import com.winandronux.printmonitor.domain.exception.UnauthorizedUserOperationException;
import com.winandronux.printmonitor.domain.exception.UserNotFoundException;
import com.winandronux.printmonitor.domain.model.Role;
import com.winandronux.printmonitor.domain.model.User;
import com.winandronux.printmonitor.domain.port.in.UserManager;
import com.winandronux.printmonitor.domain.port.out.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserManagerImpl implements UserManager {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User createUser(User user) {
        if (user.role() == Role.SUPERUSER) {
            throw new UnauthorizedUserOperationException(
                "Cannot create a SUPERUSER via this method"
            );
        }

        User userToSave = new User(
            null,
            user.username(),
            passwordEncoder.encode(user.password()),
            user.role()
        );

        return userRepository.save(userToSave);
    }

    @Override
    public void deleteUser(UUID id) {
        User user = userRepository
            .findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));

        if (user.role() == Role.SUPERUSER) {
            throw new UnauthorizedUserOperationException("Cannot delete a SUPERUSER");
        }

        userRepository.deleteById(id);
    }

    @Override
    public void changePassword(UUID id, String newPassword) {
        User user = userRepository
            .findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));

        User updatedUser = new User(
            user.id(),
            user.username(),
            passwordEncoder.encode(newPassword),
            user.role()
        );

        userRepository.save(updatedUser);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository
            .findByUsername(username)
            .orElseThrow(() -> new UserNotFoundException(username));
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }
}
