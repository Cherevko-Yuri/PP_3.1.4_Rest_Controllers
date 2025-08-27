package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.kata.spring.boot_security.demo.Dao.UserDaolmp;
import java.security.Principal;

@Controller
@RequestMapping("/user")
public class UserController {

    UserDaolmp userDaolmp;

    @Autowired
    public void setUserDaolmp (UserDaolmp userDaolmp) {
        this.userDaolmp = userDaolmp;
    }

    @GetMapping
    public String userPage (Principal principal, Model model) {
        model.addAttribute("person", userDaolmp.findByUsername(principal.getName()));
        return "userPersonPage";
    }
}
