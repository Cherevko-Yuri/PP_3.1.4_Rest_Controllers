package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dao.UserDaolmp;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImp implements UserService{
    private PasswordEncoder passwordEncoder;
    private UserDaolmp userDao;
    private RoleRepository roleRepository;


    @Autowired
    public UserServiceImp(UserDaolmp userDao, PasswordEncoder passwordEncoder, RoleRepository roleRepository) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Override
    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }

    @Override
    public User getUser(int id) {
         return userDao.getUser(id);
    }

    @Override
    @Transactional
    public void saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        List<Role> managedRoles = new ArrayList<>();
        for (Role role : user.getRoles()) {
            Role managedRole = roleRepository.findByName(role.getName());
            if (managedRole != null) {
                managedRoles.add(managedRole);
            }
        }
        user.setRoles(managedRoles);
        userDao.saveUser(user);
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        User existingUser = userDao.getUser(user.getId());
        if (existingUser == null) {
            throw new EntityNotFoundException("User not found with id: " + user.getId());
        }

        updatePassword(user, existingUser);
        updateRoles(user, existingUser);
        updateUserFields(user, existingUser);

        userDao.updateUser(existingUser);
    }

    private void updatePassword(User user, User existingUser) {
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            if (!passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }
    }

    private void updateRoles(User user, User existingUser) {
        if (user.getRoles() != null) {
            List<Role> managedRoles = user.getRoles().stream()
                    .map(role -> {
                        Role managedRole = roleRepository.findByName(role.getName());
                        if (managedRole == null) {
                            throw new EntityNotFoundException("Role not found: " + role.getName());
                        }
                        return managedRole;
                    })
                    .collect(Collectors.toList());
            existingUser.setRoles(managedRoles);
        }
    }

    private void updateUserFields(User user, User existingUser) {
        if (user.getName() != null && !user.getName().equals(existingUser.getName())) {
            existingUser.setName(user.getName());
        }

        if (user.getSurname() != null && !user.getSurname().equals(existingUser.getSurname())) {
            existingUser.setSurname(user.getSurname());
        }

        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail())) {
            existingUser.setEmail(user.getEmail());
        }

        if (user.getAge() != existingUser.getAge()) {
            existingUser.setAge(user.getAge());
        }
    }

    @Override
    @Transactional
    public void deleteUser(int id) {
        userDao.deleteUser(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userDao.findByUsername(username);
    }
}
