package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.entity.StudentProfile;
import com.swp391.projectmonitoring.entity.LecturerProfile;
import com.swp391.projectmonitoring.repository.LecturerProfileRepository;
import com.swp391.projectmonitoring.repository.StudentProfileRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_LECTURER = "LECTURER";
    private static final String ROLE_STUDENT = "STUDENT";
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_INACTIVE = "INACTIVE";

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final LecturerProfileRepository lecturerProfileRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public User createUser(User user) {
        user.setUserId(null);
        return userRepository.save(user);
    }

    @Transactional
    public User createUserWithRole(String email, String password, String fullName, String role, String status, String code) {
        String normalizedRole = normalizeRole(role);
        if (normalizedRole == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        }
        String normalizedStatus = normalizeStatus(status);
        User user = createUser(email, password, fullName, normalizedRole, normalizedStatus);
        if (ROLE_STUDENT.equals(normalizedRole)) {
            if (code == null || code.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "code is required for STUDENT");
            }
            if (!isValidStudentCode(code)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "code must match format SE######");
            }
            createStudentProfileIfMissing(user.getUserId(), code);
        } else if (ROLE_LECTURER.equals(normalizedRole)) {
            if (code != null && !code.isBlank()) {
                createLecturerProfileIfMissing(user.getUserId(), code);
            }
        }
        return user;
    }

    public User updateUser(Long userId, User user) {
        User existing = getUserById(userId);
        existing.setEmail(user.getEmail());
        existing.setPassword(user.getPassword());
        existing.setFullName(user.getFullName());
        existing.setRole(user.getRole());
        return userRepository.save(existing);
    }

    public User updateUserInfo(Long userId, String email, String password, String fullName, String status) {
        User existing = getUserById(userId);
        if (email != null && !email.isBlank()) {
            if (!email.equalsIgnoreCase(existing.getEmail())
                    && userRepository.findByEmail(email).isPresent()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
            }
            existing.setEmail(email);
        }
        if (fullName != null && !fullName.isBlank()) {
            existing.setFullName(fullName);
        }
        if (password != null && !password.isBlank()) {
            existing.setPassword(password);
        }
        if (status != null && !status.isBlank()) {
            String normalizedStatus = normalizeStatus(status);
            if (normalizedStatus == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
            }
            existing.setStatus(normalizedStatus);
        }
        return userRepository.save(existing);
    }

    public User updateUserRole(Long userId, String role) {
        User existing = getUserById(userId);
        String normalized = normalizeRole(role);
        if (normalized == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        }
        existing.setRole(normalized);
        return userRepository.save(existing);
    }

    public void deleteUser(Long userId) {
        User existing = getUserById(userId);
        userRepository.delete(existing);
    }

    private User createUser(String email, String password, String fullName, String role, String status) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        User user = User.builder()
                .email(email)
                .password(password)
                .fullName(fullName)
                .role(role)
                .status(status == null ? STATUS_ACTIVE : status)
                .build();
        return userRepository.save(user);
    }

    private void createStudentProfileIfMissing(Long studentId, String studentCode) {
        if (studentId == null) {
            return;
        }
        if (studentProfileRepository.existsById(studentId)) {
            return;
        }
        StudentProfile profile = StudentProfile.builder()
                .studentId(studentId)
                .studentCode(studentCode)
                .build();
        studentProfileRepository.save(profile);
    }

    private void createLecturerProfileIfMissing(Long lecturerId, String lecturerCode) {
        if (lecturerId == null) {
            return;
        }
        if (lecturerProfileRepository.existsById(lecturerId)) {
            return;
        }
        LecturerProfile profile = LecturerProfile.builder()
                .lecturerId(lecturerId)
                .lecturerCode(lecturerCode)
                .build();
        lecturerProfileRepository.save(profile);
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return null;
        }
        String normalized = role.trim().toUpperCase();
        if (ROLE_ADMIN.equals(normalized) || ROLE_LECTURER.equals(normalized) || ROLE_STUDENT.equals(normalized)) {
            return normalized;
        }
        return null;
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            return null;
        }
        String normalized = status.trim().toUpperCase();
        if (STATUS_ACTIVE.equals(normalized) || STATUS_INACTIVE.equals(normalized)) {
            return normalized;
        }
        return null;
    }

    private boolean isValidStudentCode(String studentCode) {
        return studentCode.matches("^SE\\d{6}$");
    }
}
