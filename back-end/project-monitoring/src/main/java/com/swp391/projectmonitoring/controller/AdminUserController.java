package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.CreateUserRequest;
import com.swp391.projectmonitoring.dto.UpdateUserRequest;
import com.swp391.projectmonitoring.dto.UserResponse;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody CreateUserRequest request) {
        User user = userService.createUserWithRole(
                request.getEmail(),
                request.getPassword(),
                request.getFullName(),
                request.getRole(),
                request.getStatus(),
                request.getCode()
        );
        return toResponse(user);
    }

    @PutMapping("/{userId}")
    public UserResponse updateUser(@PathVariable Long userId, @RequestBody UpdateUserRequest request) {
        User user = userService.updateUserInfo(
                userId,
                request.getEmail(),
                request.getPassword(),
                request.getFullName(),
                request.getStatus()
        );
        if (request.getRole() != null && !request.getRole().isBlank()) {
            user = userService.updateUserRole(userId, request.getRole());
        }
        return toResponse(user);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }
}
