package com.aiedu.reward;

import com.aiedu.common.BusinessException;
import com.aiedu.reward.dto.CreateRewardRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class RewardServiceTest {
    @Autowired
    RewardService rewardService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void redeemSchoolRewardDeductsAvailableSchoolPoints() {
        TestData data = createTestData();
        Long rewardId = rewardService.createReward(new CreateRewardRequest(
                data.adminUserId(), data.studentId(), "school", "一日班长", 50
        ));

        RewardRedemptionResponse response = rewardService.redeemReward(rewardId, data.studentId(), data.teacherUserId());

        assertThat(response.status()).isEqualTo("pending");
        assertThat(response.availableSchoolPoints()).isEqualTo(70);
        assertThat(response.availableHomePoints()).isEqualTo(30);
    }

    @Test
    void redeemHomeRewardDeductsAvailableHomePoints() {
        TestData data = createTestData();
        Long rewardId = rewardService.createReward(new CreateRewardRequest(
                data.parentUserId(), data.studentId(), "home", "选一本书", 20
        ));

        RewardRedemptionResponse response = rewardService.redeemReward(rewardId, data.studentId(), data.parentUserId());

        assertThat(response.availableSchoolPoints()).isEqualTo(120);
        assertThat(response.availableHomePoints()).isEqualTo(10);
    }

    @Test
    void redeemSchoolRewardDoesNotReduceGrowthValue() {
        TestData data = createTestData();
        Long rewardId = rewardService.createReward(new CreateRewardRequest(
                data.adminUserId(), data.studentId(), "school", "升旗举牌", 20
        ));

        RewardRedemptionResponse response = rewardService.redeemReward(rewardId, data.studentId(), data.teacherUserId());

        assertThat(response.schoolGrowthValue()).isEqualTo(200);
        assertThat(response.availableSchoolPoints()).isEqualTo(100);
    }

    @Test
    void rejectRedemptionWhenBalanceIsInsufficient() {
        TestData data = createTestData();
        Long rewardId = rewardService.createReward(new CreateRewardRequest(
                data.adminUserId(), data.studentId(), "school", "校长午餐", 200
        ));

        assertThatThrownBy(() -> rewardService.redeemReward(rewardId, data.studentId(), data.teacherUserId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("积分不足");
    }

    @Test
    void cancelRedemptionReturnsPoints() {
        TestData data = createTestData();
        Long rewardId = rewardService.createReward(new CreateRewardRequest(
                data.adminUserId(), data.studentId(), "school", "一日班长", 50
        ));
        RewardRedemptionResponse redeemed = rewardService.redeemReward(rewardId, data.studentId(), data.teacherUserId());

        RewardRedemptionResponse cancelled = rewardService.cancelRedemption(redeemed.redemptionId());

        assertThat(cancelled.status()).isEqualTo("cancelled");
        assertThat(cancelled.availableSchoolPoints()).isEqualTo(120);
        assertThat(cancelled.schoolGrowthValue()).isEqualTo(200);
    }

    private TestData createTestData() {
        Long schoolId = insertAndReturnId("INSERT INTO schools (name) VALUES (?)", "奖励测试学校");
        Long gradeId = insertAndReturnId("INSERT INTO grades (school_id, name) VALUES (?, ?)", schoolId, "三年级");
        Long classId = insertAndReturnId(
                "INSERT INTO classes (school_id, grade_id, name) VALUES (?, ?, ?)",
                schoolId,
                gradeId,
                "三年级 1 班"
        );
        Long adminUserId = insertUser(schoolId, "admin", "奖励管理员");
        Long teacherUserId = insertUser(schoolId, "teacher", "奖励老师");
        Long teacherId = insertAndReturnId("INSERT INTO teachers (user_id) VALUES (?)", teacherUserId);
        jdbcTemplate.update("INSERT INTO class_teachers (class_id, teacher_id, is_head) VALUES (?, ?, 1)", classId, teacherId);
        Long parentUserId = insertUser(schoolId, "parent", "奖励家长");
        Long parentId = insertAndReturnId("INSERT INTO parents (user_id) VALUES (?)", parentUserId);
        Long studentId = insertStudent(schoolId, "奖励学生");
        jdbcTemplate.update("INSERT INTO class_students (class_id, student_id) VALUES (?, ?)", classId, studentId);
        jdbcTemplate.update("INSERT INTO parent_student_bindings (parent_id, student_id, bind_code, active) VALUES (?, ?, ?, 1)", parentId, studentId, "REWARD");
        jdbcTemplate.update("""
                INSERT INTO student_point_accounts
                  (student_id, school_growth_value, available_school_points, available_home_points)
                VALUES (?, 200, 120, 30)
                """, studentId);
        return new TestData(schoolId, adminUserId, teacherUserId, parentUserId, studentId);
    }

    private Long insertUser(Long schoolId, String role, String name) {
        return insertAndReturnId(
                "INSERT INTO users (school_id, role, name, phone) VALUES (?, ?, ?, ?)",
                schoolId,
                role,
                name,
                "13" + Math.abs(System.nanoTime() % 1000000000L)
        );
    }

    private Long insertStudent(Long schoolId, String name) {
        return insertAndReturnId(
                "INSERT INTO students (school_id, name, student_no) VALUES (?, ?, ?)",
                schoolId,
                name,
                "R-" + System.nanoTime()
        );
    }

    private Long insertAndReturnId(String sql, Object... args) {
        jdbcTemplate.update(sql, args);
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private record TestData(
            Long schoolId,
            Long adminUserId,
            Long teacherUserId,
            Long parentUserId,
            Long studentId
    ) {
    }
}
