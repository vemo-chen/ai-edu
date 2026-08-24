package com.aiedu.classroom;

import com.aiedu.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ClassroomServiceTest {
    @Autowired
    ClassroomService classroomService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void assignStudentToClass() {
        TestData data = createTestData();

        classroomService.assignStudentToClass(data.classId(), data.studentId());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM class_students WHERE class_id = ? AND student_id = ?",
                Integer.class,
                data.classId(),
                data.studentId()
        );
        assertThat(count).isEqualTo(1);
    }

    @Test
    void assignHeadTeacherToClass() {
        TestData data = createTestData();

        classroomService.assignTeacherToClass(data.classId(), data.teacherId(), true);

        Integer isHead = jdbcTemplate.queryForObject(
                "SELECT is_head FROM class_teachers WHERE class_id = ? AND teacher_id = ?",
                Integer.class,
                data.classId(),
                data.teacherId()
        );
        assertThat(isHead).isEqualTo(1);
    }

    @Test
    void createSeatLayoutAndAssignStudent() {
        TestData data = createTestData();
        classroomService.assignStudentToClass(data.classId(), data.studentId());
        Long layoutId = classroomService.createSeatLayout(data.classId(), 4, 5);

        classroomService.assignSeat(data.classId(), data.studentId(), 2, 3);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM seat_assignments WHERE layout_id = ? AND student_id = ? AND seat_row = ? AND seat_column = ?",
                Integer.class,
                layoutId,
                data.studentId(),
                2,
                3
        );
        assertThat(count).isEqualTo(1);
    }

    @Test
    void rejectDuplicateSeatAssignment() {
        TestData data = createTestData();
        Long anotherStudentId = insertStudent(data.schoolId(), "测试学生B");
        classroomService.assignStudentToClass(data.classId(), data.studentId());
        classroomService.assignStudentToClass(data.classId(), anotherStudentId);
        classroomService.createSeatLayout(data.classId(), 4, 5);
        classroomService.assignSeat(data.classId(), data.studentId(), 2, 3);

        assertThatThrownBy(() -> classroomService.assignSeat(data.classId(), anotherStudentId, 2, 3))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("座位已被占用");
    }

    @Test
    void bindParentToStudent() {
        TestData data = createTestData();

        classroomService.bindParentToStudent(data.parentId(), data.studentId(), "BIND-1");

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM parent_student_bindings WHERE parent_id = ? AND student_id = ? AND active = 1",
                Integer.class,
                data.parentId(),
                data.studentId()
        );
        assertThat(count).isEqualTo(1);
    }

    @Test
    void allowOneParentToBindMultipleStudents() {
        TestData data = createTestData();
        Long anotherStudentId = insertStudent(data.schoolId(), "测试学生C");

        classroomService.bindParentToStudent(data.parentId(), data.studentId(), "BIND-1");
        classroomService.bindParentToStudent(data.parentId(), anotherStudentId, "BIND-2");

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM parent_student_bindings WHERE parent_id = ? AND active = 1",
                Integer.class,
                data.parentId()
        );
        assertThat(count).isEqualTo(2);
    }

    private TestData createTestData() {
        Long schoolId = insertAndReturnId("INSERT INTO schools (name) VALUES (?)", "测试学校");
        Long gradeId = insertAndReturnId("INSERT INTO grades (school_id, name) VALUES (?, ?)", schoolId, "一年级");
        Long classId = insertAndReturnId(
                "INSERT INTO classes (school_id, grade_id, name) VALUES (?, ?, ?)",
                schoolId,
                gradeId,
                "一年级 1 班"
        );
        Long teacherUserId = insertAndReturnId(
                "INSERT INTO users (school_id, role, name, phone) VALUES (?, ?, ?, ?)",
                schoolId,
                "teacher",
                "测试老师",
                "teacher-" + System.nanoTime()
        );
        Long teacherId = insertAndReturnId("INSERT INTO teachers (user_id) VALUES (?)", teacherUserId);
        Long parentUserId = insertAndReturnId(
                "INSERT INTO users (school_id, role, name, phone) VALUES (?, ?, ?, ?)",
                schoolId,
                "parent",
                "测试家长",
                "parent-" + System.nanoTime()
        );
        Long parentId = insertAndReturnId("INSERT INTO parents (user_id) VALUES (?)", parentUserId);
        Long studentId = insertStudent(schoolId, "测试学生A");
        return new TestData(schoolId, classId, teacherId, parentId, studentId);
    }

    private Long insertStudent(Long schoolId, String name) {
        return insertAndReturnId(
                "INSERT INTO students (school_id, name, student_no) VALUES (?, ?, ?)",
                schoolId,
                name,
                "S-" + System.nanoTime()
        );
    }

    private Long insertAndReturnId(String sql, Object... args) {
        jdbcTemplate.update(sql, args);
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private record TestData(Long schoolId, Long classId, Long teacherId, Long parentId, Long studentId) {
    }
}
