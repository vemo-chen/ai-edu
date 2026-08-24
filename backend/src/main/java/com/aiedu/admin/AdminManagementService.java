package com.aiedu.admin;

import com.aiedu.common.BusinessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class AdminManagementService {
    private final JdbcTemplate jdbcTemplate;

    public AdminManagementService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> listClasses() {
        return jdbcTemplate.queryForList("""
                SELECT c.id, c.school_id, c.grade_id, c.name, g.name AS grade_name, s.name AS school_name
                FROM classes c
                JOIN grades g ON g.id = c.grade_id
                JOIN schools s ON s.id = c.school_id
                ORDER BY c.id
                """);
    }

    public Map<String, Object> getClass(Long classId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT c.id, c.school_id, c.grade_id, c.name, g.name AS grade_name, s.name AS school_name
                FROM classes c
                JOIN grades g ON g.id = c.grade_id
                JOIN schools s ON s.id = c.school_id
                WHERE c.id = ?
                """, classId);
        if (rows.isEmpty()) {
            throw new BusinessException("班级不存在");
        }
        return rows.get(0);
    }

    @Transactional
    public Long createClass(ClassCommand command) {
        validateClass(command);
        jdbcTemplate.update(
                "INSERT INTO classes (school_id, grade_id, name) VALUES (?, ?, ?)",
                command.schoolId(),
                command.gradeId(),
                command.name().trim()
        );
        return lastInsertId();
    }

    @Transactional
    public void updateClass(Long classId, ClassCommand command) {
        validateClass(command);
        int updated = jdbcTemplate.update(
                "UPDATE classes SET school_id = ?, grade_id = ?, name = ? WHERE id = ?",
                command.schoolId(),
                command.gradeId(),
                command.name().trim(),
                classId
        );
        if (updated == 0) {
            throw new BusinessException("班级不存在");
        }
    }

    @Transactional
    public void deleteClass(Long classId) {
        List<Long> layoutIds = jdbcTemplate.queryForList("SELECT id FROM seat_layouts WHERE class_id = ?", Long.class, classId);
        for (Long layoutId : layoutIds) {
            jdbcTemplate.update("DELETE FROM seat_assignments WHERE layout_id = ?", layoutId);
        }
        jdbcTemplate.update("DELETE FROM seat_layouts WHERE class_id = ?", classId);
        jdbcTemplate.update("DELETE FROM class_students WHERE class_id = ?", classId);
        jdbcTemplate.update("DELETE FROM class_teachers WHERE class_id = ?", classId);
        int deleted = jdbcTemplate.update("DELETE FROM classes WHERE id = ?", classId);
        if (deleted == 0) {
            throw new BusinessException("班级不存在");
        }
    }

    public List<Map<String, Object>> listStudents(Long schoolId) {
        if (schoolId == null) {
            return jdbcTemplate.queryForList("""
                    SELECT id, school_id, name, student_no, created_at
                    FROM students
                    ORDER BY id
                    """);
        }
        return jdbcTemplate.queryForList("""
                SELECT id, school_id, name, student_no, created_at
                FROM students
                WHERE school_id = ?
                ORDER BY id
                """, schoolId);
    }

    public Map<String, Object> getStudent(Long studentId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, school_id, name, student_no, created_at
                FROM students
                WHERE id = ?
                """, studentId);
        if (rows.isEmpty()) {
            throw new BusinessException("学生不存在");
        }
        return rows.get(0);
    }

    @Transactional
    public Long createStudent(StudentCommand command) {
        validateStudent(command);
        jdbcTemplate.update(
                "INSERT INTO students (school_id, name, student_no) VALUES (?, ?, ?)",
                command.schoolId(),
                command.name().trim(),
                blankToNull(command.studentNo())
        );
        Long studentId = lastInsertId();
        jdbcTemplate.update("""
                INSERT INTO student_point_accounts
                (student_id, school_growth_value, available_school_points, available_home_points)
                VALUES (?, 0, 0, 0)
                """, studentId);
        return studentId;
    }

    @Transactional
    public void updateStudent(Long studentId, StudentCommand command) {
        validateStudent(command);
        int updated = jdbcTemplate.update(
                "UPDATE students SET school_id = ?, name = ?, student_no = ? WHERE id = ?",
                command.schoolId(),
                command.name().trim(),
                blankToNull(command.studentNo()),
                studentId
        );
        if (updated == 0) {
            throw new BusinessException("学生不存在");
        }
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        jdbcTemplate.update("DELETE FROM class_students WHERE student_id = ?", studentId);
        jdbcTemplate.update("DELETE FROM parent_student_bindings WHERE student_id = ?", studentId);
        jdbcTemplate.update("DELETE FROM seat_assignments WHERE student_id = ?", studentId);
        jdbcTemplate.update("DELETE FROM student_point_accounts WHERE student_id = ?", studentId);
        jdbcTemplate.update("DELETE FROM student_assets WHERE student_id = ?", studentId);
        jdbcTemplate.update("DELETE FROM pets WHERE student_id = ?", studentId);
        int deleted = jdbcTemplate.update("DELETE FROM students WHERE id = ?", studentId);
        if (deleted == 0) {
            throw new BusinessException("学生不存在");
        }
    }

    public List<Map<String, Object>> listTeachers(Long schoolId) {
        if (schoolId == null) {
            return jdbcTemplate.queryForList("""
                    SELECT t.id, t.user_id, u.school_id, u.name, u.phone, u.username, u.created_at
                    FROM teachers t
                    JOIN users u ON u.id = t.user_id
                    ORDER BY t.id
                    """);
        }
        return jdbcTemplate.queryForList("""
                SELECT t.id, t.user_id, u.school_id, u.name, u.phone, u.username, u.created_at
                FROM teachers t
                JOIN users u ON u.id = t.user_id
                WHERE u.school_id = ?
                ORDER BY t.id
                """, schoolId);
    }

    public Map<String, Object> getTeacher(Long teacherId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT t.id, t.user_id, u.school_id, u.name, u.phone, u.username, u.created_at
                FROM teachers t
                JOIN users u ON u.id = t.user_id
                WHERE t.id = ?
                """, teacherId);
        if (rows.isEmpty()) {
            throw new BusinessException("老师不存在");
        }
        return rows.get(0);
    }

    @Transactional
    public Long createTeacher(TeacherCommand command) {
        validateTeacher(command);
        jdbcTemplate.update("""
                INSERT INTO users (school_id, role, name, phone, username, password)
                VALUES (?, 'teacher', ?, ?, ?, ?)
                """,
                command.schoolId(),
                command.name().trim(),
                blankToNull(command.phone()),
                blankToNull(command.username()),
                blankToNull(command.password())
        );
        Long userId = lastInsertId();
        jdbcTemplate.update("INSERT INTO teachers (user_id) VALUES (?)", userId);
        return lastInsertId();
    }

    @Transactional
    public void updateTeacher(Long teacherId, TeacherCommand command) {
        validateTeacher(command);
        Long userId = teacherUserId(teacherId);
        int updated = jdbcTemplate.update("""
                UPDATE users
                SET school_id = ?, name = ?, phone = ?, username = ?, password = ?
                WHERE id = ?
                """,
                command.schoolId(),
                command.name().trim(),
                blankToNull(command.phone()),
                blankToNull(command.username()),
                blankToNull(command.password()),
                userId
        );
        if (updated == 0) {
            throw new BusinessException("老师不存在");
        }
    }

    @Transactional
    public void deleteTeacher(Long teacherId) {
        Long userId = teacherUserId(teacherId);
        jdbcTemplate.update("DELETE FROM class_teachers WHERE teacher_id = ?", teacherId);
        int deleted = jdbcTemplate.update("DELETE FROM teachers WHERE id = ?", teacherId);
        if (deleted == 0) {
            throw new BusinessException("老师不存在");
        }
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", userId);
    }

    private void validateClass(ClassCommand command) {
        if (command.schoolId() == null || command.gradeId() == null || isBlank(command.name())) {
            throw new BusinessException("班级信息不完整");
        }
    }

    private void validateStudent(StudentCommand command) {
        if (command.schoolId() == null || isBlank(command.name())) {
            throw new BusinessException("学生信息不完整");
        }
    }

    private void validateTeacher(TeacherCommand command) {
        if (command.schoolId() == null || isBlank(command.name())) {
            throw new BusinessException("老师信息不完整");
        }
    }

    private Long teacherUserId(Long teacherId) {
        List<Long> ids = jdbcTemplate.queryForList("SELECT user_id FROM teachers WHERE id = ?", Long.class, teacherId);
        if (ids.isEmpty()) {
            throw new BusinessException("老师不存在");
        }
        return ids.get(0);
    }

    private Long lastInsertId() {
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
