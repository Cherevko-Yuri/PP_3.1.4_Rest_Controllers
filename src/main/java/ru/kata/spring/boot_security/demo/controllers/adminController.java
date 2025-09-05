package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.service.UserServicelmp;
import javax.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class adminController {

    UserServicelmp userServicelmp;
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    public void setUserServicelmp(UserServicelmp userServicelmp) {
        this.userServicelmp = userServicelmp;
    }


    @GetMapping
    public String startPage(Model model, Principal principal, Authentication authentication) {
        model.addAttribute("person", userServicelmp.findByUsername(principal.getName()));
        model.addAttribute("listUsers", userServicelmp.getAllUsers());
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("newUser", new User());
        model.addAttribute("allRoles", roles);
        model.addAttribute("isAdmin", authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
        return "Page";
    }

    @PostMapping("/createUser")
    public String createUser(@ModelAttribute("newUser") @Valid User user, BindingResult bindingResult, Model model) {
        List<Role> roles = roleRepository.findAll();
        if (bindingResult.hasErrors()) {
            model.addAttribute("allRoles", roles);
            return "redirect:/admin";
        }
        userServicelmp.saveUser(user);
        return "redirect:/admin";

    }

    @DeleteMapping("/deleteUser/{id}")
    public String deleteUser(@PathVariable("id") int id) {
        userServicelmp.deleteUser(id);
        return "redirect:/admin";
    }

    @PostMapping("/changeUser")
    public String changeUser(@RequestParam int id,
                             @RequestParam String name,
                             @RequestParam String surname,
                             @RequestParam int age,
                             @RequestParam String email,
                             @RequestParam(required = false) String password,
                             @RequestParam(value = "roles", required = false) Set<String> roles) {
        userServicelmp.updateUser(id,name,surname,age,email,password,roles);
        return "redirect:/admin";
    }
}
