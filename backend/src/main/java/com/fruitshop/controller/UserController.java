package com.fruitshop.controller;

import com.fruitshop.dto.ChangePasswordRequest;
import com.fruitshop.dto.MessageResponse;
import com.fruitshop.dto.UpdateProfileRequest;
import com.fruitshop.dto.UserResponse;
import com.fruitshop.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ===== Current user =====

    @GetMapping("/api/user/profile")
    public UserResponse profile() {
        return userService.getProfile();
    }

    @PutMapping("/api/user/profile")
    public UserResponse updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        return userService.updateProfile(req);
    }

    @PutMapping("/api/user/password")
    public ResponseEntity<MessageResponse> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(req);
        return ResponseEntity.ok(new MessageResponse("Password updated"));
    }

    // ===== Admin user management =====

    @GetMapping("/api/admin/users")
    public List<UserResponse> all() {
        return userService.getAllUsers();
    }

    @PutMapping("/api/admin/users/{id}/block")
    public UserResponse setBlocked(@PathVariable Long id, @RequestParam boolean blocked) {
        return userService.setBlocked(id, blocked);
    }

    @PutMapping("/api/admin/users/{id}/admin")
    public UserResponse setAdmin(@PathVariable Long id, @RequestParam boolean admin) {
        return userService.setAdmin(id, admin);
    }

    @DeleteMapping("/api/admin/users/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.ok(new MessageResponse("User deleted"));
    }
}
