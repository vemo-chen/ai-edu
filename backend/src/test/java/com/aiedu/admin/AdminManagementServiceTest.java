package com.aiedu.admin;

import com.aiedu.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class AdminManagementServiceTest {
    @Autowired
    AdminManagementService adminManagementService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void createUpdateListAndDeleteClass() {
        TestSchool school = createSchool();

        Long classId = adminManagementService.createClass(new ClassCommand(school.schoolId(), school.gradeId(), "一年级 1 班"));
        adminManagementService.updateClass(classId, new ClassCommand(school.schoolId(), school.gradeId(), "一年级 2 班"));
        List<Map<String, Object>> classes = adminManagementService.listClasses();

        assertThat(classes).anySatisfy(item -> {
            assertThat(item.get("id")).isEqualTo(classId);
            assertThat(item.get("name")).isEqualTo("一年级 2 班");
            assertThat(item.get("school_name")).isEqualTo("管理测试学校");
        });

        adminManagementService.deleteClass(classId);

        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM classes WHERE id = ?", Integer.class, classId);
        assertThat(count).isZero();
    }

    @Test
    void createUpdateListAndDeleteStudent() {
        TestSchool school = createSchool();

        Long studentId = adminManagementService.createStudent(new StudentCommand(school.schoolId(), "测试学生", "S-100"));
        adminManagementService.updateStudent(studentId, new StudentCommand(school.schoolId(), "测试学生改", "S-101"));
        List<Map<String, Object>> students = adminManagementService.listStudents(school.schoolId());

        assertThat(students).anySatisfy(item -> {
            assertThat(item.get("id")).isEqualTo(studentId);
            assertThat(item.get("name")).isEqualTo("测试学生改");
            assertThat(item.get("student_no")).isEqualTo("S-101");
        });

        adminManagementService.deleteStudent(studentId);

        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM students WHERE id = ?", Integer.class, studentId);
        assertThat(count).isZero();
    }

    @Test
    void createUpdateListAndDeleteTeacher() {
        TestSchool school = createSchool();

        Long teacherId = adminManagementService.createTeacher(new TeacherCommand(school.schoolId(), "测试老师", "13900000001", "teacher-a", "pw-a"));
        adminManagementService.updateTeacher(teacherId, new TeacherCommand(school.schoolId(), "测试老师改", "13900000002", "teacher-b", "pw-b"));
        List<Map<String, Object>> teachers = adminManagementService.listTeachers(school.schoolId());

        assertThat(teachers).anySatisfy(item -> {
            assertThat(item.get("id")).isEqualTo(teacherId);
            assertThat(item.get("name")).isEqualTo("测试老师改");
            assertThat(item.get("phone")).isEqualTo("13900000002");
            assertThat(item.get("username")).isEqualTo("teacher-b");
        });

        adminManagementService.deleteTeacher(teacherId);

        Integer teacherCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM teachers WHERE id = ?", Integer.class, teacherId);
        Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, "teacher-b");
        assertThat(teacherCount).isZero();
        assertThat(userCount).isZero();
    }

    @Test
    void rejectUpdatingMissingStudent() {
        TestSchool school = createSchool();

        assertThatThrownBy(() -> adminManagementService.updateStudent(999999L, new StudentCommand(school.schoolId(), "不存在", "S-X")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("学生不存在");
    }

    private TestSchool createSchool() {
        Long schoolId = insertAndReturnId("INSERT INTO schools (name) VALUES (?)", "管理测试学校");
        Long gradeId = insertAndReturnId("INSERT INTO grades (school_id, name) VALUES (?, ?)", schoolId, "一年级");
        return new TestSchool(schoolId, gradeId);
    }

    private Long insertAndReturnId(String sql, Object... args) {
        jdbcTemplate.update(sql, args);
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private record TestSchool(Long schoolId, Long gradeId) {
    }
}
