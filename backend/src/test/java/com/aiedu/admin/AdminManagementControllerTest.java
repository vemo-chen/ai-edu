package com.aiedu.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminManagementControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void exposeStudentTeacherAndClassCrudEndpoints() throws Exception {
        Long schoolId = insertAndReturnId("INSERT INTO schools (name) VALUES (?)", "接口测试学校");
        Long gradeId = insertAndReturnId("INSERT INTO grades (school_id, name) VALUES (?, ?)", schoolId, "一年级");

        mockMvc.perform(post("/api/admin/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"schoolId":%d,"name":"接口学生","studentNo":"S-API"}
                                """.formatted(schoolId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").isNumber());

        mockMvc.perform(post("/api/admin/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"schoolId":%d,"name":"接口老师","phone":"13900000011","username":"api-teacher","password":"pw"}
                                """.formatted(schoolId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.teacherId").isNumber());

        String classBody = """
                {"schoolId":%d,"gradeId":%d,"name":"接口班级"}
                """.formatted(schoolId, gradeId);
        Long classId = insertAndReturnId("INSERT INTO classes (school_id, grade_id, name) VALUES (?, ?, ?)", schoolId, gradeId, "待更新班级");
        mockMvc.perform(put("/api/classes/{classId}", classId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(classBody))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/classes/{classId}", classId))
                .andExpect(status().isOk());
    }

    private Long insertAndReturnId(String sql, Object... args) {
        jdbcTemplate.update(sql, args);
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }
}
