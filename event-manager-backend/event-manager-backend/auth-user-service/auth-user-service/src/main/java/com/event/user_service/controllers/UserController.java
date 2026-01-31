package com.event.user_service.controllers;

import com.event.user_service.entities.User;
import com.event.user_service.repositories.UserRepository;
import com.event.user_service.services.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
@CrossOrigin("*")
public class UserController {

    private final UserRepository userRepository;
    private final AuthService authService;

    public UserController(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @GetMapping
    public List<User> getAll() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return authService.register(user);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody User loginRequest) {
        return authService.login(loginRequest.getUsername(), loginRequest.getPassword());
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User updated) {
        User u = userRepository.findById(id).orElse(null);
        if (u == null)
            return null;

        u.setNom(updated.getNom());
        u.setPrenom(updated.getPrenom());
        u.setPhoto(updated.getPhoto());
        u.setUsername(updated.getUsername());
        if (updated.getPassword() != null && !updated.getPassword().isEmpty()) {
            // Usually we shouldn't update password like this, but keeping it simple for now
            u.setPassword(updated.getPassword());
        }
        u.setRole(updated.getRole());

        return userRepository.save(u);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userRepository.deleteById(id);
    }

    @GetMapping("/search")
    public List<User> searchUsers(@RequestParam String username) {
        return userRepository.findByUsernameContainingIgnoreCase(username);
    }
}
