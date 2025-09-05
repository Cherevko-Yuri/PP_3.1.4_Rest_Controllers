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
    public void updateUser(int id,String name,String surname,int age,String email,String password, Set <String> roles) {
        User existingUser = userDao.getUser(id);
        if (password == null || password.isEmpty()) {
            existingUser.setPassword(existingUser.getPassword());
        } else if (!passwordEncoder.encode(password).equals(existingUser.getPassword())) {
            existingUser.setPassword(passwordEncoder.encode(password));
        }
        if (roles == null || roles.isEmpty()) {
            existingUser.setRoles(existingUser.getRoles());
        } else {
            Set<Role> managedRoles = new HashSet<>();
            Set<Role> usersRole = new HashSet<>();
            for (String roleStr : roles) {
                usersRole.add(roleRepository.findByName(roleStr));
            }
            for (Role role : usersRole) {
                Role managedRole = roleRepository.findByName(role.getName());
                if (managedRole != null) {
                    managedRoles.add(managedRole);
                }
            }
            existingUser.setRoles(managedRoles);
        }
        if (name != null || !existingUser.getName().equals(name)) existingUser.setName(name);
        if (surname != null || !existingUser.getSurname().equals(surname)) existingUser.setSurname(surname);
        if (email != null || !existingUser.getEmail().equals(email)) existingUser.setEmail(email);
        if (existingUser.getAge() != age) existingUser.setAge(age);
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
