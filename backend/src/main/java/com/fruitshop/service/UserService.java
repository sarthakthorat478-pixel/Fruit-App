package com.fruitshop.service;

import com.fruitshop.dto.ChangePasswordRequest;
import com.fruitshop.dto.UpdateProfileRequest;
import com.fruitshop.dto.UserResponse;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Role;
import com.fruitshop.model.User;
import com.fruitshop.repository.RoleRepository;
import com.fruitshop.repository.UserRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       CurrentUserProvider currentUserProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserProvider = currentUserProvider;
    }

    // ===== Profile (current user) =====

    public UserResponse getProfile() {
        return UserResponse.from(currentUserProvider.getCurrentUser());
    }

    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest req) {
        User user = currentUserProvider.getCurrentUser();
        user.setFullName(req.fullName());
        user.setMobile(req.mobile());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        User user = currentUserProvider.getCurrentUser();
        if (!passwordEncoder.matches(req.currentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
    }

    // ===== Admin =====

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse setBlocked(Long id, boolean blocked) {
        User target = requireOther(id, "block/unblock");
        target.setBlocked(blocked);
        return UserResponse.from(userRepository.save(target));
    }

    @Transactional
    public UserResponse setAdmin(Long id, boolean admin) {
        User target = requireOther(id, "change roles for");
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .or(() -> roleRepository.findByName("ADMIN"))
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));
        Role userRole = roleRepository.findByName("ROLE_USER")
                .or(() -> roleRepository.findByName("USER"))
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));
        if (admin) {
            target.addRole(adminRole);
        } else {
            target.getRoles().removeIf(r -> r.getName().contains("ADMIN"));
            target.addRole(userRole);
        }
        return UserResponse.from(userRepository.save(target));
    }

    public void delete(Long id) {
        User target = requireOther(id, "delete");
        userRepository.delete(target);
    }

    private User requireOther(Long id, String action) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (target.getId().equals(currentUserProvider.getCurrentUser().getId())) {
            throw new BadRequestException("You cannot " + action + " your own account");
        }
        return target;
    }
}
