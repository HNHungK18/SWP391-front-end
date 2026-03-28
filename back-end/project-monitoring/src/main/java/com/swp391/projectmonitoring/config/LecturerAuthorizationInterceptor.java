package com.swp391.projectmonitoring.config;

import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class LecturerAuthorizationInterceptor implements HandlerInterceptor {

    private static final String SESSION_USER_ID = "USER_ID";
    private static final String ROLE_LECTURER = "LECTURER";

    private final UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpStatus.OK.value());
            return true;
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Not logged in");
            return false;
        }

        Object value = session.getAttribute(SESSION_USER_ID);
        Long userId = coerceUserId(value);
        if (userId == null) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid session");
            return false;
        }

        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty() || user.get().getRole() == null
                || !ROLE_LECTURER.equalsIgnoreCase(user.get().getRole())) {
            response.sendError(HttpStatus.FORBIDDEN.value(), "Lecturer access required");
            return false;
        }

        return true;
    }

    private Long coerceUserId(Object value) {
        if (value instanceof Long id) {
            return id;
        }
        if (value instanceof Integer id) {
            return id.longValue();
        }
        return null;
    }
}
