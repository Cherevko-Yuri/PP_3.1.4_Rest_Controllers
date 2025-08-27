package ru.kata.spring.boot_security.demo.Service;

import ru.kata.spring.boot_security.demo.Entity.User;
import java.util.List;

public interface UserService {
    List<User> getAllUsers();

    User getUser(int id);

    void saveUser(User user);

    void updateUser(User user);

    void deleteUser(int id);

    User findByUsername(String username);
}
