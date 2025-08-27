package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.Entity.Role;
import ru.kata.spring.boot_security.demo.Entity.User;
import ru.kata.spring.boot_security.demo.Repository.RoleRepository;
import ru.kata.spring.boot_security.demo.Service.UserServicelmp;
import javax.validation.Valid;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    UserServicelmp userServicelmp;
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    public void setUserServicelmp (UserServicelmp userServicelmp) {
        this.userServicelmp = userServicelmp;
    }

    @GetMapping("/{id}")
    public String showUserPage (@RequestParam("id") int id, Model model) {
        model.addAttribute("person", userServicelmp.getUser(id));
        return "PersonPage";
    }

    @GetMapping
    public String startPage (Model model, Principal principal) {
        model.addAttribute("person", userServicelmp.findByUsername(principal.getName()));
        return "PersonPage";
    }

    @GetMapping("/listUsers")
    public String listUsers (Model model) {
        model.addAttribute("listUsers", userServicelmp.getAllUsers());
        return "listUsersPage";
    }

    @GetMapping("/addUser")
    public String addUser (Model model) {
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("newUser", new User());
        model.addAttribute("allRoles", roles);
        return "addUserPage";
    }

    @PostMapping("/createUser")
    public String createUser (@ModelAttribute("newUser") @Valid User user, BindingResult bindingResult, Model model) {
        List<Role> roles = roleRepository.findAll();
        if(bindingResult.hasErrors()) {
            model.addAttribute("allRoles", roles);
            return "/addUserPage";
        }
        userServicelmp.saveUser(user);
        return "redirect:/admin/listUsers";

    }

    @PostMapping("/deleteUser")
    public String deleteUser (@ModelAttribute("id") int id) {
        userServicelmp.deleteUser(id);
        return "redirect:/admin/listUsers";
    }

    @PostMapping("/updateUser")
    public String updateUsers (@ModelAttribute("id") int id, Model model){
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("user", userServicelmp.getUser(id));
        model.addAttribute("allRoles", roles);
        return "updateUsersPage";
    }

    @PostMapping("/changeUser")
    public String updateUser (@ModelAttribute("user") @Valid User user, BindingResult bindingResult, Model model) {
        List<Role> roles = roleRepository.findAll();
        if (bindingResult.hasErrors()) {
            System.out.println(bindingResult);
            model.addAttribute("allRoles", roles);
            return "updateUsersPage";
        } else {
            userServicelmp.updateUser(user);
            return "redirect:/admin/listUsers";
        }
    }
}
