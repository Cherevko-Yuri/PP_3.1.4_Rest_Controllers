package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dao.UserDaolmp;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserServicelmp implements UserService{
    private PasswordEncoder passwordEncoder;
    private UserDaolmp userDao;
    @Autowired
    RoleRepository roleRepository;


    @Autowired
    public UserServicelmp(UserDaolmp userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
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
        Set<Role> managedRoles = new HashSet<>();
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
        User existingUser = userDao.getUser(user.getId());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            if (!passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            existingUser.setRoles(user.getRoles());
        } else {
            Set<Role> managedRoles = new HashSet<>();
            Set<Role> usersRole = new HashSet<>();
            for (Role roleStr : user.getRoles()) {
                usersRole.add(roleRepository.findByName(roleStr.getName()));
            }
            for (Role role : usersRole) {
                Role managedRole = roleRepository.findByName(role.getName());
                if (managedRole != null) {
                    managedRoles.add(managedRole);
                }
            }
            existingUser.setRoles(managedRoles);
        }
        if (user.getName() != null || !existingUser.getName().equals(user.getName())) existingUser.setName(user.getName());
        if (user.getSurname() != null || !existingUser.getSurname().equals(user.getSurname())) existingUser.setSurname(user.getSurname());
        if (user.getEmail() != null || !existingUser.getEmail().equals(user.getEmail())) existingUser.setEmail(user.getEmail());
        if (existingUser.getAge() != user.getAge()) existingUser.setAge(user.getAge());
        userDao.updateUser(existingUser);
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
