package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.exception_handling.NoSuchUserException;
import ru.kata.spring.boot_security.demo.service.UserService;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RestControler {

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public ResponseEntity<?> getListUser() {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            throw new NoSuchUserException("Database is empty");
        }
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserFromId(@PathVariable("id") int id) {
        User user = userService.getUser(id);
        if (user == null) {
            throw new NoSuchUserException("User with id: " + id + " is not in database");
        }
        return ResponseEntity.ok(user);

    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        userService.saveUser(user);
        if (user == null) {
            throw new NoSuchUserException("User not save");
        }
        return ResponseEntity.ok(user);
    }

    @PutMapping("/users")
    public ResponseEntity<?> updateUser (@RequestBody User user) {
        userService.updateUser(user);
        if (user == null) {
            throw new NoSuchUserException("User is not update");
        }
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser (@PathVariable("id") int id) {
        User user = userService.getUser(id);
        userService.deleteUser(id);
        if (user == null) {
            throw new NoSuchUserException("User with id: " + id + " is not in database");
        }
        return ResponseEntity.ok().build();
    }

}