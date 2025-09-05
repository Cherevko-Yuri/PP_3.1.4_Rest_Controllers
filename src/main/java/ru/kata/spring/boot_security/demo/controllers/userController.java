package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.service.UserServicelmp;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/user")
public class userController {

     UserServicelmp userServicelmp;
     @Autowired
    public void setUserServicelmp(UserServicelmp userServicelmp) {
        this.userServicelmp = userServicelmp;
    }
    @Autowired
    private RoleRepository roleRepository;

    @GetMapping
    public String userPage (Principal principal, Model model, Authentication authentication) {
        model.addAttribute("person", userServicelmp.findByUsername(principal.getName()));
        model.addAttribute("listUsers", userServicelmp.getAllUsers());
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("newUser", new User());
        model.addAttribute("allRoles", roles);
        model.addAttribute("isAdmin",authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
        return "Page";
    }
}
