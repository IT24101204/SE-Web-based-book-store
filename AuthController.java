package org.example.bookretail.controller;

import org.example.bookretail.model.User;
import org.example.bookretail.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Set;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping({"/", "/index"})
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") User formUser, BindingResult result, Model model) {
        if (userRepository.existsByEmail(formUser.getEmail())) {
            result.rejectValue("email", "exists", "Email already registered");
        }
        if (result.hasErrors()) {
            return "register";
        }

        formUser.setPassword(passwordEncoder.encode(formUser.getPassword()));

        // Assign role based on email domain as convenience default
        String email = formUser.getEmail();
        if (email.contains("admin.com")) {
            formUser.setRoles(Set.of("ROLE_ADMIN"));
        } else if (email.contains("staff.com")) {
            formUser.setRoles(Set.of("ROLE_STAFF"));
        } else {
            formUser.setRoles(Set.of("ROLE_CUSTOMER"));
        }

        userRepository.save(formUser);
        return "redirect:/login?registered";
    }
}





