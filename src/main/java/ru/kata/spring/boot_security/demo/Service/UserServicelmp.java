package ru.kata.spring.boot_security.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.Dao.UserDaolmp;
import ru.kata.spring.boot_security.demo.Entity.Role;
import ru.kata.spring.boot_security.demo.Entity.User;
import ru.kata.spring.boot_security.demo.Repository.RoleRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserServicelmp implements UserService{
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private UserDaolmp userDao;
    @Autowired
    RoleRepository roleRepository;

    @Autowired
    public UserServicelmp(UserDaolmp userDao) {
        this.userDao = userDao;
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
        if (!user.getPassword().equals(existingUser.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(existingUser.getPassword());
        }
        Set<Role> managedRoles = new HashSet<>();
        for (Role role : user.getRoles()) {
            Role managedRole = roleRepository.findByName(role.getName());
            if (managedRole != null) {
                managedRoles.add(managedRole);
            }
        }
        user.setRoles(managedRoles);
        userDao.updateUser(user);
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
