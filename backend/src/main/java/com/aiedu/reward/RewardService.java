package com.aiedu.reward;

import com.aiedu.common.BusinessException;
import com.aiedu.reward.dto.CreateRewardRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class RewardService {
    private final JdbcTemplate jdbcTemplate;

    public RewardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> listRewards(String scope) {
        if (scope == null || scope.isBlank()) {
            return jdbcTemplate.queryForList("""
                    SELECT id, school_id, reward_scope, owner_parent_id, name, cost, enabled
                    FROM rewards
                    WHERE enabled = 1
                    ORDER BY id DESC
                    """);
        }
        return jdbcTemplate.queryForList("""
                SELECT id, school_id, reward_scope, owner_parent_id, name, cost, enabled
                FROM rewards
                WHERE enabled = 1 AND reward_scope = ?
                ORDER BY id DESC
                """, scope);
    }

    @Transactional
    public Long createReward(CreateRewardRequest request) {
        validateRewardRequest(request);
        Long schoolId = schoolIdForReward(request);
        Long ownerParentId = null;
        if ("home".equals(request.scope())) {
            ownerParentId = parentIdByUserId(request.requesterUserId());
            validateParentBinding(ownerParentId, request.studentId());
        }
        jdbcTemplate.update("""
                INSERT INTO rewards (school_id, reward_scope, owner_parent_id, name, cost, enabled)
                VALUES (?, ?, ?, ?, ?, 1)
                """, schoolId, request.scope(), ownerParentId, request.name(), request.cost());
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    @Transactional
    public RewardRedemptionResponse redeemReward(Long rewardId, Long studentId, Long requesterUserId) {
        Map<String, Object> reward = reward(rewardId);
        String scope = (String) reward.get("reward_scope");
        int cost = ((Number) reward.get("cost")).intValue();
        if ("home".equals(scope)) {
            Long parentId = parentIdByUserId(requesterUserId);
            validateParentBinding(parentId, studentId);
        }

        Map<String, Object> account = account(studentId);
        int schoolGrowthValue = ((Number) account.get("school_growth_value")).intValue();
        int availableSchoolPoints = ((Number) account.get("available_school_points")).intValue();
        int availableHomePoints = ((Number) account.get("available_home_points")).intValue();

        if ("school".equals(scope)) {
            if (availableSchoolPoints < cost) {
                throw new BusinessException("积分不足");
            }
            availableSchoolPoints -= cost;
        } else if ("home".equals(scope)) {
            if (availableHomePoints < cost) {
                throw new BusinessException("积分不足");
            }
            availableHomePoints -= cost;
        } else {
            throw new BusinessException("不支持的奖励类型");
        }

        updateAccount(studentId, schoolGrowthValue, availableSchoolPoints, availableHomePoints);
        jdbcTemplate.update("""
                INSERT INTO reward_redemptions (reward_id, student_id, requester_user_id, cost, status)
                VALUES (?, ?, ?, ?, 'pending')
                """, rewardId, studentId, requesterUserId, cost);
        Long redemptionId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return new RewardRedemptionResponse(redemptionId, "pending", schoolGrowthValue, availableSchoolPoints, availableHomePoints);
    }

    @Transactional
    public RewardRedemptionResponse completeRedemption(Long redemptionId) {
        jdbcTemplate.update("UPDATE reward_redemptions SET status = 'completed' WHERE id = ?", redemptionId);
        Map<String, Object> redemption = redemption(redemptionId);
        Map<String, Object> account = account(((Number) redemption.get("student_id")).longValue());
        return response(redemptionId, "completed", account);
    }

    @Transactional
    public RewardRedemptionResponse cancelRedemption(Long redemptionId) {
        Map<String, Object> redemption = redemption(redemptionId);
        String status = (String) redemption.get("status");
        if ("cancelled".equals(status)) {
            Map<String, Object> account = account(((Number) redemption.get("student_id")).longValue());
            return response(redemptionId, "cancelled", account);
        }
        if ("completed".equals(status)) {
            throw new BusinessException("已完成兑换不能取消");
        }

        Long rewardId = ((Number) redemption.get("reward_id")).longValue();
        Long studentId = ((Number) redemption.get("student_id")).longValue();
        int cost = ((Number) redemption.get("cost")).intValue();
        String scope = (String) reward(rewardId).get("reward_scope");

        Map<String, Object> account = account(studentId);
        int schoolGrowthValue = ((Number) account.get("school_growth_value")).intValue();
        int availableSchoolPoints = ((Number) account.get("available_school_points")).intValue();
        int availableHomePoints = ((Number) account.get("available_home_points")).intValue();
        if ("school".equals(scope)) {
            availableSchoolPoints += cost;
        } else if ("home".equals(scope)) {
            availableHomePoints += cost;
        }
        updateAccount(studentId, schoolGrowthValue, availableSchoolPoints, availableHomePoints);
        jdbcTemplate.update("UPDATE reward_redemptions SET status = 'cancelled' WHERE id = ?", redemptionId);
        return new RewardRedemptionResponse(redemptionId, "cancelled", schoolGrowthValue, availableSchoolPoints, availableHomePoints);
    }

    private void validateRewardRequest(CreateRewardRequest request) {
        if (request.requesterUserId() == null) {
            throw new BusinessException("创建人不能为空");
        }
        if (!List.of("school", "home").contains(request.scope())) {
            throw new BusinessException("不支持的奖励类型");
        }
        if (request.name() == null || request.name().isBlank()) {
            throw new BusinessException("奖励名称不能为空");
        }
        if (request.cost() <= 0) {
            throw new BusinessException("兑换分值必须大于 0");
        }
        if ("home".equals(request.scope()) && request.studentId() == null) {
            throw new BusinessException("家庭奖励必须指定学生");
        }
    }

    private Long schoolIdForReward(CreateRewardRequest request) {
        if (request.studentId() != null) {
            return jdbcTemplate.queryForObject("SELECT school_id FROM students WHERE id = ?", Long.class, request.studentId());
        }
        return jdbcTemplate.queryForObject("SELECT school_id FROM users WHERE id = ?", Long.class, request.requesterUserId());
    }

    private void validateParentBinding(Long parentId, Long studentId) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM parent_student_bindings
                WHERE parent_id = ? AND student_id = ? AND active = 1
                """, Integer.class, parentId, studentId);
        if (count == null || count == 0) {
            throw new BusinessException("家长未绑定该学生");
        }
    }

    private Long parentIdByUserId(Long userId) {
        List<Long> ids = jdbcTemplate.queryForList("SELECT id FROM parents WHERE user_id = ? LIMIT 1", Long.class, userId);
        if (ids.isEmpty()) {
            throw new BusinessException("当前用户不是家长");
        }
        return ids.get(0);
    }

    private Map<String, Object> reward(Long rewardId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, school_id, reward_scope, owner_parent_id, name, cost, enabled
                FROM rewards
                WHERE id = ? AND enabled = 1
                """, rewardId);
        if (rows.isEmpty()) {
            throw new BusinessException("奖励不存在");
        }
        return rows.get(0);
    }

    private Map<String, Object> redemption(Long redemptionId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, reward_id, student_id, requester_user_id, cost, status FROM reward_redemptions WHERE id = ?",
                redemptionId
        );
        if (rows.isEmpty()) {
            throw new BusinessException("兑换记录不存在");
        }
        return rows.get(0);
    }

    private Map<String, Object> account(Long studentId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT school_growth_value, available_school_points, available_home_points
                FROM student_point_accounts
                WHERE student_id = ?
                """, studentId);
        if (rows.isEmpty()) {
            throw new BusinessException("学生积分账户不存在");
        }
        return rows.get(0);
    }

    private void updateAccount(Long studentId, int schoolGrowthValue, int availableSchoolPoints, int availableHomePoints) {
        jdbcTemplate.update("""
                UPDATE student_point_accounts
                SET school_growth_value = ?, available_school_points = ?, available_home_points = ?
                WHERE student_id = ?
                """, schoolGrowthValue, availableSchoolPoints, availableHomePoints, studentId);
    }

    private RewardRedemptionResponse response(Long redemptionId, String status, Map<String, Object> account) {
        return new RewardRedemptionResponse(
                redemptionId,
                status,
                ((Number) account.get("school_growth_value")).intValue(),
                ((Number) account.get("available_school_points")).intValue(),
                ((Number) account.get("available_home_points")).intValue()
        );
    }
}
