package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.AuthUserResponse;
import com.swp391.projectmonitoring.dto.LoginRequest;
import com.swp391.projectmonitoring.dto.LoginResponse;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.TeamMemberRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import com.swp391.projectmonitoring.service.AuthService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String SESSION_USER_ID = "USER_ID";
    private static final String ROLE_STUDENT = "STUDENT";
    private static final String TEAM_MEMBER_ACTIVE = "ACTIVE";

    private final AuthService authService;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request, HttpSession session) {
        User user = authService.login(request.getEmail(), request.getPassword());
        session.setAttribute(SESSION_USER_ID, user.getUserId());
        return LoginResponse.builder()
                .user(toAuthUser(user))
                .accessToken(session.getId())
                .build();
    }

    @GetMapping("/me")
    public AuthUserResponse me(HttpSession session) {
        Long userId = getSessionUserId(session);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in"));
        return toAuthUser(user);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        session.invalidate();
    }

    private Long getSessionUserId(HttpSession session) {
        Object value = session.getAttribute(SESSION_USER_ID);
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        if (value instanceof Long id) {
            return id;
        }
        if (value instanceof Integer id) {
            return id.longValue();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session");
    }

    private AuthUserResponse toAuthUser(User user) {
        return AuthUserResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .studentRole(resolveStudentRole(user))
                .build();
    }

    private String resolveStudentRole(User user) {
        if (user == null || user.getRole() == null) {
            return null;
        }
        if (!ROLE_STUDENT.equalsIgnoreCase(user.getRole())) {
            return null;
        }
        return teamMemberRepository
                .findFirstByStudentIdAndStatusAndMemberRoleOrderByJoinedAtDesc(
                        user.getUserId(), TEAM_MEMBER_ACTIVE, "LEADER")
                .or(() -> teamMemberRepository.findFirstByStudentIdAndStatusOrderByJoinedAtDesc(
                        user.getUserId(), TEAM_MEMBER_ACTIVE))
                .map(teamMember -> teamMember.getMemberRole())
                .orElse(null);
    }

}
