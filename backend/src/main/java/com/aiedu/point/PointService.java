package com.aiedu.point;

import com.aiedu.common.BusinessException;
import com.aiedu.point.dto.CreatePointRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PointService {
    private static final int HOME_WEEKLY_AWARD_LIMIT = 50;

    private final JdbcTemplate jdbcTemplate;

    public PointService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public PointSummaryResponse createTransaction(CreatePointRequest request) {
        validateRequest(request);
        Long schoolId = studentSchoolId(request.studentId());
        Long targetClassId = studentClassId(request.studentId());
        Long sourceClassId = teacherClassId(request.operatorUserId());

        if ("home".equals(request.scope())) {
            validateParentCanOperate(request.operatorUserId(), request.studentId());
            validateHomeWeeklyLimit(request);
        }

        boolean needsReview = "school".equals(request.scope())
                && "deduct".equals(request.direction())
                && sourceClassId != null
                && targetClassId != null
                && !sourceClassId.equals(targetClassId);

        if (needsReview) {
            Long transactionId = insertTransaction(
                    schoolId,
                    request,
                    sourceClassId,
                    targetClassId,
                    0,
                    "pending"
            );
            Long reviewId = insertReview(transactionId);
            PointAccountSnapshot account = accountSnapshot(request.studentId());
            return new PointSummaryResponse(
                    transactionId,
                    reviewId,
                    "pending",
                    account.schoolGrowthValue(),
                    account.availableSchoolPoints(),
                    account.availableHomePoints()
            );
        }

        PointCalculationResult calculation = applyToAccount(request.studentId(), request.scope(), request.direction(), request.value());
        Long transactionId = insertTransaction(
                schoolId,
                request,
                sourceClassId,
                targetClassId,
                calculation.appliedValue(),
                "not_required"
        );
        return response(transactionId, null, "not_required", calculation);
    }

    public PointSummaryResponse studentSummary(Long studentId) {
        PointAccountSnapshot account = accountSnapshot(studentId);
        return new PointSummaryResponse(null, null, "not_required",
                account.schoolGrowthValue(),
                account.availableSchoolPoints(),
                account.availableHomePoints());
    }

    public List<Map<String, Object>> studentTransactions(Long studentId) {
        return jdbcTemplate.queryForList("""
                SELECT id, student_id, operator_user_id, point_scope, direction, value, applied_value, reason, review_status, created_at
                FROM point_transactions
                WHERE student_id = ?
                ORDER BY created_at DESC, id DESC
                """, studentId);
    }

    public List<Map<String, Object>> pendingReviews() {
        return jdbcTemplate.queryForList("""
                SELECT pr.id AS review_id, pr.transaction_id, pt.student_id, st.name AS student_name,
                       pt.operator_user_id, pt.value, pt.reason, pt.created_at
                FROM point_reviews pr
                JOIN point_transactions pt ON pt.id = pr.transaction_id
                JOIN students st ON st.id = pt.student_id
                WHERE pr.status = 'pending'
                ORDER BY pt.created_at DESC
                """);
    }

    public List<Map<String, Object>> classRanking(Long classId) {
        return jdbcTemplate.queryForList("""
                SELECT st.id AS student_id, st.name AS student_name,
                       COALESCE(SUM(CASE
                         WHEN pt.point_scope = 'school' AND pt.direction = 'award' THEN pt.applied_value
                         WHEN pt.point_scope = 'school' AND pt.direction = 'deduct' THEN -pt.applied_value
                         ELSE 0
                       END), 0) AS behavior_score
                FROM class_students cs
                JOIN students st ON st.id = cs.student_id
                LEFT JOIN point_transactions pt ON pt.student_id = st.id AND pt.review_status IN ('not_required', 'approved')
                WHERE cs.class_id = ?
                GROUP BY st.id, st.name
                ORDER BY behavior_score DESC, st.id
                """, classId);
    }

    @Transactional
    public PointSummaryResponse approveReview(Long reviewId, Long reviewerUserId) {
        Map<String, Object> review = review(reviewId);
        if (!"pending".equals(review.get("status"))) {
            throw new BusinessException("审核记录不是待审核状态");
        }
        Map<String, Object> transaction = transaction(((Number) review.get("transaction_id")).longValue());
        Long studentId = ((Number) transaction.get("student_id")).longValue();
        PointCalculationResult calculation = applyToAccount(
                studentId,
                (String) transaction.get("point_scope"),
                (String) transaction.get("direction"),
                ((Number) transaction.get("value")).intValue()
        );
        jdbcTemplate.update(
                "UPDATE point_transactions SET applied_value = ?, review_status = 'approved' WHERE id = ?",
                calculation.appliedValue(),
                transaction.get("id")
        );
        jdbcTemplate.update(
                "UPDATE point_reviews SET reviewer_user_id = ?, status = 'approved', reviewed_at = CURRENT_TIMESTAMP WHERE id = ?",
                reviewerUserId,
                reviewId
        );
        return response(((Number) transaction.get("id")).longValue(), reviewId, "approved", calculation);
    }

    @Transactional
    public PointSummaryResponse rejectReview(Long reviewId, Long reviewerUserId, String rejectionReason) {
        Map<String, Object> review = review(reviewId);
        if (!"pending".equals(review.get("status"))) {
            throw new BusinessException("审核记录不是待审核状态");
        }
        Map<String, Object> transaction = transaction(((Number) review.get("transaction_id")).longValue());
        jdbcTemplate.update(
                "UPDATE point_transactions SET review_status = 'rejected' WHERE id = ?",
                transaction.get("id")
        );
        jdbcTemplate.update(
                "UPDATE point_reviews SET reviewer_user_id = ?, status = 'rejected', rejection_reason = ?, reviewed_at = CURRENT_TIMESTAMP WHERE id = ?",
                reviewerUserId,
                rejectionReason,
                reviewId
        );
        PointAccountSnapshot account = accountSnapshot(((Number) transaction.get("student_id")).longValue());
        return new PointSummaryResponse(
                ((Number) transaction.get("id")).longValue(),
                reviewId,
                "rejected",
                account.schoolGrowthValue(),
                account.availableSchoolPoints(),
                account.availableHomePoints()
        );
    }

    private void validateRequest(CreatePointRequest request) {
        if (request.operatorUserId() == null || request.studentId() == null) {
            throw new BusinessException("操作者和学生不能为空");
        }
        if (request.reason() == null || request.reason().isBlank()) {
            throw new BusinessException("积分理由不能为空");
        }
        if (request.value() <= 0) {
            throw new BusinessException("积分值必须大于 0");
        }
        if (!List.of("school", "home").contains(request.scope())) {
            throw new BusinessException("不支持的积分类型");
        }
        if (!List.of("award", "deduct").contains(request.direction())) {
            throw new BusinessException("不支持的积分方向");
        }
    }

    private void validateParentCanOperate(Long operatorUserId, Long studentId) {
        Long parentId = parentIdByUserId(operatorUserId);
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM parent_student_bindings WHERE parent_id = ? AND student_id = ? AND active = 1",
                Integer.class,
                parentId,
                studentId
        );
        if (count == null || count == 0) {
            throw new BusinessException("家长未绑定该学生");
        }
    }

    private void validateHomeWeeklyLimit(CreatePointRequest request) {
        if (!"award".equals(request.direction())) {
            return;
        }
        Integer weeklyAward = jdbcTemplate.queryForObject("""
                SELECT COALESCE(SUM(value), 0)
                FROM point_transactions
                WHERE operator_user_id = ?
                  AND student_id = ?
                  AND point_scope = 'home'
                  AND direction = 'award'
                  AND review_status = 'not_required'
                  AND created_at >= DATE_SUB(CURRENT_DATE, INTERVAL WEEKDAY(CURRENT_DATE) DAY)
                """, Integer.class, request.operatorUserId(), request.studentId());
        int current = weeklyAward == null ? 0 : weeklyAward;
        if (current + request.value() > HOME_WEEKLY_AWARD_LIMIT) {
            throw new BusinessException("家庭分本周加分已达上限");
        }
    }

    private PointCalculationResult applyToAccount(Long studentId, String scope, String direction, int value) {
        PointAccountSnapshot current = accountSnapshot(studentId);
        PointCalculationResult result = PointCalculator.apply(current, scope, direction, value);
        jdbcTemplate.update("""
                UPDATE student_point_accounts
                SET school_growth_value = ?, available_school_points = ?, available_home_points = ?
                WHERE student_id = ?
                """,
                result.schoolGrowthValue(),
                result.availableSchoolPoints(),
                result.availableHomePoints(),
                studentId);
        return result;
    }

    private PointAccountSnapshot accountSnapshot(Long studentId) {
        ensureAccount(studentId);
        Map<String, Object> account = jdbcTemplate.queryForMap("""
                SELECT school_growth_value, available_school_points, available_home_points
                FROM student_point_accounts
                WHERE student_id = ?
                """, studentId);
        return new PointAccountSnapshot(
                ((Number) account.get("school_growth_value")).intValue(),
                ((Number) account.get("available_school_points")).intValue(),
                ((Number) account.get("available_home_points")).intValue()
        );
    }

    private void ensureAccount(Long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM student_point_accounts WHERE student_id = ?",
                Integer.class,
                studentId
        );
        if (count != null && count > 0) {
            return;
        }
        jdbcTemplate.update("""
                INSERT INTO student_point_accounts (student_id, school_growth_value, available_school_points, available_home_points)
                VALUES (?, 0, 0, 0)
                """, studentId);
    }

    private Long insertTransaction(
            Long schoolId,
            CreatePointRequest request,
            Long sourceClassId,
            Long targetClassId,
            int appliedValue,
            String reviewStatus
    ) {
        jdbcTemplate.update("""
                INSERT INTO point_transactions
                  (school_id, student_id, operator_user_id, source_class_id, target_class_id,
                   point_scope, direction, value, applied_value, reason, rule_id, review_status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                schoolId,
                request.studentId(),
                request.operatorUserId(),
                sourceClassId,
                targetClassId,
                request.scope(),
                request.direction(),
                request.value(),
                appliedValue,
                request.reason(),
                request.ruleId(),
                reviewStatus);
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private Long insertReview(Long transactionId) {
        jdbcTemplate.update(
                "INSERT INTO point_reviews (transaction_id, status) VALUES (?, 'pending')",
                transactionId
        );
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private PointSummaryResponse response(Long transactionId, Long reviewId, String reviewStatus, PointCalculationResult result) {
        return new PointSummaryResponse(
                transactionId,
                reviewId,
                reviewStatus,
                result.schoolGrowthValue(),
                result.availableSchoolPoints(),
                result.availableHomePoints()
        );
    }

    private Long studentSchoolId(Long studentId) {
        return jdbcTemplate.queryForObject("SELECT school_id FROM students WHERE id = ?", Long.class, studentId);
    }

    private Long studentClassId(Long studentId) {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT class_id FROM class_students WHERE student_id = ? ORDER BY id DESC LIMIT 1",
                Long.class,
                studentId
        );
        return ids.isEmpty() ? null : ids.get(0);
    }

    private Long teacherClassId(Long userId) {
        List<Long> ids = jdbcTemplate.queryForList("""
                SELECT ct.class_id
                FROM teachers t
                JOIN class_teachers ct ON ct.teacher_id = t.id
                WHERE t.user_id = ?
                ORDER BY ct.is_head DESC, ct.id DESC
                LIMIT 1
                """, Long.class, userId);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private Long parentIdByUserId(Long userId) {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM parents WHERE user_id = ? LIMIT 1",
                Long.class,
                userId
        );
        if (ids.isEmpty()) {
            throw new BusinessException("当前用户不是家长");
        }
        return ids.get(0);
    }

    private Map<String, Object> review(Long reviewId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, transaction_id, status FROM point_reviews WHERE id = ?",
                reviewId
        );
        if (rows.isEmpty()) {
            throw new BusinessException("审核记录不存在");
        }
        return rows.get(0);
    }

    private Map<String, Object> transaction(Long transactionId) {
        return jdbcTemplate.queryForMap(
                "SELECT * FROM point_transactions WHERE id = ?",
                transactionId
        );
    }
}
