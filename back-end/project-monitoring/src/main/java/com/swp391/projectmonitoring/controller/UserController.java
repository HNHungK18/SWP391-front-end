package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.UserResponse;
import com.swp391.projectmonitoring.entity.LecturerProfile;
import com.swp391.projectmonitoring.entity.StudentProfile;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.LecturerProfileRepository;
import com.swp391.projectmonitoring.repository.StudentProfileRepository;
import com.swp391.projectmonitoring.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final StudentProfileRepository studentProfileRepository;
    private final LecturerProfileRepository lecturerProfileRepository;

    @GetMapping
    public List<UserResponse> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String code) {
        List<User> users = loadUsers(role, email, code);
        return users.stream().map(this::toResponse).toList();
    }

    @GetMapping("/{userId}")
    public UserResponse getUserById(@PathVariable Long userId) {
        return toResponse(userService.getUserById(userId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody User user) {
        return toResponse(userService.createUser(user));
    }

    @PutMapping("/{userId}")
    public UserResponse updateUser(@PathVariable Long userId, @RequestBody User user) {
        return toResponse(userService.updateUser(userId, user));
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
    }

    private List<User> loadUsers(String role, String email, String code) {
        List<User> base;
        if (role != null && !role.isBlank()) {
            base = userService.getAllUsers().stream()
                    .filter(u -> u.getRole() != null && u.getRole().equalsIgnoreCase(role))
                    .toList();
        } else {
            base = userService.getAllUsers();
        }

        if (email != null && !email.isBlank()) {
            String needle = email.toLowerCase();
            base = base.stream()
                    .filter(u -> u.getEmail() != null && u.getEmail().toLowerCase().contains(needle))
                    .toList();
        }

        if (code == null || code.isBlank()) {
            return base;
        }

        Set<Long> matchedIds = new HashSet<>();
        if (role == null || role.isBlank() || "STUDENT".equalsIgnoreCase(role)) {
            studentProfileRepository.findByStudentCodeContainingIgnoreCase(code)
                    .forEach(p -> matchedIds.add(p.getStudentId()));
        }
        if (role == null || role.isBlank() || "LECTURER".equalsIgnoreCase(role)) {
            lecturerProfileRepository.findByLecturerCodeContainingIgnoreCase(code)
                    .forEach(p -> matchedIds.add(p.getLecturerId()));
        }

        List<User> result = new ArrayList<>();
        for (User user : base) {
            if (matchedIds.contains(user.getUserId())) {
                result.add(user);
            }
        }
        return result;
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .status(user.getStatus())
                .code(resolveCode(user))
                .build();
    }

    private String resolveCode(User user) {
        if (user == null || user.getRole() == null) {
            return null;
        }
        String role = user.getRole().toUpperCase();
        if ("STUDENT".equals(role)) {
            Optional<StudentProfile> profile = studentProfileRepository.findById(user.getUserId());
            return profile.map(StudentProfile::getStudentCode).orElse(null);
        }
        if ("LECTURER".equals(role)) {
            Optional<LecturerProfile> profile = lecturerProfileRepository.findById(user.getUserId());
            return profile.map(LecturerProfile::getLecturerCode).orElse(null);
        }
        return null;
    }
}
