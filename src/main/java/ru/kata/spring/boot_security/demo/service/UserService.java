package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.entity.User;
import java.util.List;
import java.util.Set;

public interface UserService {
    List<User> getAllUsers();

    User getUser(int id);

    void saveUser(User user);

    void updateUser(int id,String name,String surname,int age,String email,String password, Set<String> roles);

    void deleteUser(int id);

    User findByUsername(String username);
}
