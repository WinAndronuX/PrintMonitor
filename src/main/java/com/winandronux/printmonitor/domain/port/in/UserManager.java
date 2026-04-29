package com.winandronux.printmonitor.domain.port.in;

import com.winandronux.printmonitor.domain.model.User;
import java.util.List;
import java.util.UUID;

public interface UserManager {
    User createUser(User user);
    void deleteUser(UUID id);
    void changePassword(UUID id, String newPassword);
    User findByUsername(String username);
    List<User> findAll();
}
