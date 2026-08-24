package com.aiedu.auth;

import com.aiedu.common.BusinessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AuthService {
    private final JdbcTemplate jdbcTemplate;

    public AuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public LoginResponse login(LoginRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new BusinessException("账号和密码不能为空");
        }

        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, role, name, password
                FROM users
                WHERE username = ?
                LIMIT 1
                """, request.username());
        if (rows.isEmpty() || !request.password().equals(rows.get(0).get("password"))) {
            throw new BusinessException("账号或密码错误");
        }

        Map<String, Object> user = rows.get(0);
        String role = (String) user.get("role");
        return new LoginResponse(
                ((Number) user.get("id")).longValue(),
                role,
                (String) user.get("name"),
                "demo-token-" + role
        );
    }
}
