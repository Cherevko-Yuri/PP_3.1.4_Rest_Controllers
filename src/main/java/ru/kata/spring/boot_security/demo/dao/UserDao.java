package ru.kata.spring.boot_security.demo.dao;

import ru.kata.spring.boot_security.demo.entity.User;
import java.util.List;

public interface UserDao {

    List<User> getAllUsers();

    User getUser(int id);

    User findByUsername(String username);

    void saveUser(User user);

    void deleteUser(int id);

    void updateUser(User user);

}
