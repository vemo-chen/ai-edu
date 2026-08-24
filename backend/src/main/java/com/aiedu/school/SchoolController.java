package com.aiedu.school;

import com.aiedu.common.ApiResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schools")
public class SchoolController {
    private final JdbcTemplate jdbcTemplate;

    public SchoolController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listSchools() {
        return ApiResponse.ok(jdbcTemplate.queryForList("SELECT id, name, created_at FROM schools ORDER BY id"));
    }
}
