package com.aiedu.point;

import com.aiedu.common.BusinessException;
import com.aiedu.point.dto.CreatePointRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class PointServiceTest {
    @Autowired
    PointService pointService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void sameClassTeacherAwardTakesEffectImmediately() {
        TestData data = createTestData();

        PointSummaryResponse result = pointService.createTransaction(new CreatePointRequest(
                data.teacherUserId(), data.studentId(), "school", "award", 5, "上课举手", null
        ));

        assertThat(result.reviewStatus()).isEqualTo("not_required");
        assertThat(result.schoolGrowthValue()).isEqualTo(5);
        assertThat(result.availableSchoolPoints()).isEqualTo(5);
        assertTransactionCount(data.studentId(), "not_required", 1);
    }

    @Test
    void crossClassTeacherAwardTakesEffectImmediately() {
        TestData data = createTestData();
        Long otherTeacherUserId = createTeacherForNewClass(data.schoolId(), data.gradeId());

        PointSummaryResponse result = pointService.createTransaction(new CreatePointRequest(
                otherTeacherUserId, data.studentId(), "school", "award", 5, "主动帮忙", null
        ));

        assertThat(result.reviewStatus()).isEqualTo("not_required");
        assertThat(result.schoolGrowthValue()).isEqualTo(5);
        assertThat(result.availableSchoolPoints()).isEqualTo(5);
    }

    @Test
    void crossClassTeacherDeductionCreatesPendingReview() {
        TestData data = createTestData();
        Long otherTeacherUserId = createTeacherForNewClass(data.schoolId(), data.gradeId());

        PointSummaryResponse result = pointService.createTransaction(new CreatePointRequest(
                otherTeacherUserId, data.studentId(), "school", "deduct", 3, "走廊奔跑", null
        ));

        assertThat(result.reviewStatus()).isEqualTo("pending");
        assertThat(result.availableSchoolPoints()).isEqualTo(0);
        assertTransactionCount(data.studentId(), "pending", 1);
        Integer reviewCount = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM point_reviews pr
                JOIN point_transactions pt ON pt.id = pr.transaction_id
                WHERE pr.status = 'pending' AND pt.student_id = ?
                """, Integer.class, data.studentId());
        assertThat(reviewCount).isEqualTo(1);
    }

    @Test
    void approvedDeductionUpdatesAvailableSchoolPoints() {
        TestData data = createTestData();
        pointService.createTransaction(new CreatePointRequest(
                data.teacherUserId(), data.studentId(), "school", "award", 10, "课堂表现", null
        ));
        Long otherTeacherUserId = createTeacherForNewClass(data.schoolId(), data.gradeId());
        PointSummaryResponse pending = pointService.createTransaction(new CreatePointRequest(
                otherTeacherUserId, data.studentId(), "school", "deduct", 4, "课间冲撞", null
        ));

        PointSummaryResponse approved = pointService.approveReview(pending.reviewId(), data.teacherUserId());

        assertThat(approved.availableSchoolPoints()).isEqualTo(6);
        assertThat(approved.schoolGrowthValue()).isEqualTo(10);
        assertThat(approved.reviewStatus()).isEqualTo("approved");
    }

    @Test
    void rejectedDeductionDoesNotUpdateBalance() {
        TestData data = createTestData();
        pointService.createTransaction(new CreatePointRequest(
                data.teacherUserId(), data.studentId(), "school", "award", 10, "课堂表现", null
        ));
        Long otherTeacherUserId = createTeacherForNewClass(data.schoolId(), data.gradeId());
        PointSummaryResponse pending = pointService.createTransaction(new CreatePointRequest(
                otherTeacherUserId, data.studentId(), "school", "deduct", 4, "误记", null
        ));

        PointSummaryResponse rejected = pointService.rejectReview(pending.reviewId(), data.teacherUserId(), "不是本班学生所为");

        assertThat(rejected.availableSchoolPoints()).isEqualTo(10);
        assertThat(rejected.schoolGrowthValue()).isEqualTo(10);
        assertThat(rejected.reviewStatus()).isEqualTo("rejected");
    }

    @Test
    void parentHomeAwardRespectsWeeklyLimit() {
        TestData data = createTestData();

        pointService.createTransaction(new CreatePointRequest(
                data.parentUserId(), data.studentId(), "home", "award", 45, "整理房间", null
        ));

        assertThatThrownBy(() -> pointService.createTransaction(new CreatePointRequest(
                data.parentUserId(), data.studentId(), "home", "award", 6, "主动阅读", null
        ))).isInstanceOf(BusinessException.class)
                .hasMessageContaining("家庭分本周加分已达上限");
    }

    @Test
    void parentCannotCreateHomePointForUnboundStudent() {
        TestData data = createTestData();
        Long unboundStudentId = insertStudent(data.schoolId(), "未绑定学生");
        insertAccount(unboundStudentId);

        assertThatThrownBy(() -> pointService.createTransaction(new CreatePointRequest(
                data.parentUserId(), unboundStudentId, "home", "award", 5, "主动阅读", null
        ))).isInstanceOf(BusinessException.class)
                .hasMessageContaining("家长未绑定该学生");
    }

    private TestData createTestData() {
        Long schoolId = insertAndReturnId("INSERT INTO schools (name) VALUES (?)", "积分测试学校");
        Long gradeId = insertAndReturnId("INSERT INTO grades (school_id, name) VALUES (?, ?)", schoolId, "二年级");
        Long classId = insertAndReturnId(
                "INSERT INTO classes (school_id, grade_id, name) VALUES (?, ?, ?)",
                schoolId,
                gradeId,
                "二年级 1 班"
        );
        Long teacherUserId = insertUser(schoolId, "teacher", "积分老师");
        Long teacherId = insertAndReturnId("INSERT INTO teachers (user_id) VALUES (?)", teacherUserId);
        jdbcTemplate.update("INSERT INTO class_teachers (class_id, teacher_id, is_head) VALUES (?, ?, 1)", classId, teacherId);
        Long parentUserId = insertUser(schoolId, "parent", "积分家长");
        Long parentId = insertAndReturnId("INSERT INTO parents (user_id) VALUES (?)", parentUserId);
        Long studentId = insertStudent(schoolId, "积分学生");
        jdbcTemplate.update("INSERT INTO class_students (class_id, student_id) VALUES (?, ?)", classId, studentId);
        jdbcTemplate.update("INSERT INTO parent_student_bindings (parent_id, student_id, bind_code, active) VALUES (?, ?, ?, 1)", parentId, studentId, "POINT");
        insertAccount(studentId);
        return new TestData(schoolId, gradeId, classId, teacherUserId, parentUserId, studentId);
    }

    private Long createTeacherForNewClass(Long schoolId, Long gradeId) {
        Long classId = insertAndReturnId(
                "INSERT INTO classes (school_id, grade_id, name) VALUES (?, ?, ?)",
                schoolId,
                gradeId,
                "二年级 " + System.nanoTime() + " 班"
        );
        Long userId = insertUser(schoolId, "teacher", "跨班老师");
        Long teacherId = insertAndReturnId("INSERT INTO teachers (user_id) VALUES (?)", userId);
        jdbcTemplate.update("INSERT INTO class_teachers (class_id, teacher_id, is_head) VALUES (?, ?, 0)", classId, teacherId);
        return userId;
    }

    private Long insertUser(Long schoolId, String role, String name) {
        return insertAndReturnId(
                "INSERT INTO users (school_id, role, name, phone) VALUES (?, ?, ?, ?)",
                schoolId,
                role,
                name,
                role + "-" + System.nanoTime()
        );
    }

    private Long insertStudent(Long schoolId, String name) {
        return insertAndReturnId(
                "INSERT INTO students (school_id, name, student_no) VALUES (?, ?, ?)",
                schoolId,
                name,
                "P-" + System.nanoTime()
        );
    }

    private void insertAccount(Long studentId) {
        jdbcTemplate.update(
                "INSERT INTO student_point_accounts (student_id, school_growth_value, available_school_points, available_home_points) VALUES (?, 0, 0, 0)",
                studentId
        );
    }

    private void assertTransactionCount(Long studentId, String reviewStatus, int expected) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM point_transactions WHERE student_id = ? AND review_status = ?",
                Integer.class,
                studentId,
                reviewStatus
        );
        assertThat(count).isEqualTo(expected);
    }

    private Long insertAndReturnId(String sql, Object... args) {
        jdbcTemplate.update(sql, args);
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private record TestData(
            Long schoolId,
            Long gradeId,
            Long classId,
            Long teacherUserId,
            Long parentUserId,
            Long studentId
    ) {
    }
}
