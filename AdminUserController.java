package org.example.bookretail.controller;

import org.example.bookretail.model.User;
import org.example.bookretail.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin-users";
    }

    @PostMapping("/{id}/roles")
    public String updateRoles(@PathVariable Long id, @RequestParam("role") String role) {
        User user = userRepository.findById(id).orElseThrow();
        Set<String> newRoles = new LinkedHashSet<>();
        if (role == null || role.isBlank()) {
            newRoles.add("ROLE_CUSTOMER");
        } else {
            newRoles.add(role);
        }
        user.setRoles(newRoles);
        userRepository.save(user);
        return "redirect:/admin/users?updated";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users?deleted";
    }
}


