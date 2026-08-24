INSERT INTO classes (id, school_id, grade_id, name) VALUES
(2, 1, 1, '三年级 1 班');

INSERT INTO users (id, school_id, role, name, phone) VALUES
(4, 1, 'teacher', '李老师', '13800000003'),
(5, 1, 'teacher', '赵老师', '13800000004'),
(6, 1, 'parent', '林小雨家长', '13800000005'),
(7, 1, 'parent', '周航家长', '13800000006'),
(8, 1, 'parent', '许诺家长', '13800000007'),
(9, 1, 'parent', '高远家长', '13800000008'),
(10, 1, 'parent', '宋晴家长', '13800000009');

INSERT INTO teachers (id, user_id) VALUES
(2, 4),
(3, 5);

INSERT INTO class_teachers (class_id, teacher_id, is_head) VALUES
(1, 2, 0),
(2, 3, 1);

INSERT INTO parents (id, user_id) VALUES
(2, 6),
(3, 7),
(4, 8),
(5, 9),
(6, 10);

INSERT INTO students (id, school_id, name, student_no) VALUES
(2, 1, '林小雨', 'S2026002'),
(3, 1, '周航', 'S2026003'),
(4, 1, '许诺', 'S2026004'),
(5, 1, '高远', 'S2026005'),
(6, 1, '宋晴', 'S2026006'),
(7, 1, '何乐', 'S2026007'),
(8, 1, '唐一鸣', 'S2026008'),
(9, 1, '沈星', 'S2026009'),
(10, 1, '陆然', 'S2026010'),
(11, 1, '邵宁', 'S2026011'),
(12, 1, '韩悦', 'S2026012'),
(13, 1, '丁可', 'S2026013'),
(14, 1, '罗晨', 'S2026014'),
(15, 1, '马睿', 'S2026015'),
(16, 1, '曹安', 'S2026016'),
(17, 1, '郑语', 'S2026017'),
(18, 1, '叶青', 'S2026018'),
(19, 1, '蒋明', 'S2026019'),
(20, 1, '白鹿', 'S2026020'),
(21, 1, '吴桐', 'S2026021'),
(22, 1, '乔乐', 'S2026022'),
(23, 1, '秦知', 'S2026023'),
(24, 1, '顾北', 'S2026024');

INSERT INTO class_students (class_id, student_id) VALUES
(1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),
(1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13),
(1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19),
(1, 20), (1, 21), (1, 22), (1, 23), (1, 24);

INSERT INTO parent_student_bindings (parent_id, student_id, bind_code, active) VALUES
(2, 2, 'LY2026', 1),
(3, 3, 'ZH2026', 1),
(4, 4, 'XN2026', 1),
(5, 5, 'GY2026', 1),
(6, 6, 'SQ2026', 1);

INSERT INTO seat_assignments (layout_id, student_id, seat_row, seat_column) VALUES
(1, 2, 1, 2),
(1, 3, 1, 3),
(1, 4, 1, 4),
(1, 5, 2, 1),
(1, 6, 2, 2),
(1, 7, 2, 3),
(1, 8, 2, 4),
(1, 9, 3, 1),
(1, 10, 3, 2),
(1, 11, 3, 3),
(1, 12, 3, 4),
(1, 13, 4, 1),
(1, 14, 4, 2),
(1, 15, 4, 3),
(1, 16, 4, 4),
(1, 17, 5, 1),
(1, 18, 5, 2),
(1, 19, 5, 3),
(1, 20, 5, 4),
(1, 21, 6, 1),
(1, 22, 6, 2),
(1, 23, 6, 3),
(1, 24, 6, 4);

INSERT INTO point_categories (id, school_id, name) VALUES
(2, 1, '品德类'),
(3, 1, '习惯类');

INSERT INTO point_rules (school_id, category_id, owner_scope, class_id, name, direction, default_value, enabled) VALUES
(1, 1, 'school', NULL, '晨读认真', 'award', 3, 1),
(1, 1, 'school', NULL, '作业优秀', 'award', 5, 1),
(1, 2, 'school', NULL, '助人为乐', 'award', 5, 1),
(1, 2, 'school', NULL, '文明守纪', 'award', 3, 1),
(1, 3, 'school', NULL, '坐姿端正', 'award', 2, 1),
(1, 3, 'school', NULL, '卫生干净', 'award', 3, 1),
(1, 3, 'school', NULL, '课间奔跑', 'deduct', 2, 1),
(1, 3, 'school', NULL, '忘带作业', 'deduct', 3, 1);

UPDATE student_point_accounts
SET school_growth_value = 128,
    available_school_points = 76,
    available_home_points = 18
WHERE student_id = 1;

INSERT INTO student_point_accounts (student_id, school_growth_value, available_school_points, available_home_points) VALUES
(2, 156, 88, 22),
(3, 94, 42, 8),
(4, 205, 131, 35),
(5, 72, 29, 10),
(6, 118, 64, 16),
(7, 45, 21, 0),
(8, 132, 80, 0),
(9, 67, 33, 0),
(10, 183, 110, 0),
(11, 58, 22, 0),
(12, 144, 70, 0),
(13, 99, 51, 0),
(14, 121, 62, 0),
(15, 85, 39, 0),
(16, 176, 104, 0),
(17, 61, 28, 0),
(18, 109, 56, 0),
(19, 147, 73, 0),
(20, 38, 18, 0),
(21, 166, 92, 0),
(22, 112, 60, 0),
(23, 73, 31, 0),
(24, 91, 46, 0);

INSERT INTO point_transactions
(school_id, student_id, operator_user_id, source_class_id, target_class_id, point_scope, direction, value, applied_value, reason, rule_id, review_status, created_at)
VALUES
(1, 1, 2, 1, 1, 'school', 'award', 5, 5, '上课举手，回答完整', 1, 'not_required', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(1, 1, 2, 1, 1, 'school', 'award', 5, 5, '作业书写认真', 3, 'not_required', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(1, 1, 2, 1, 1, 'school', 'deduct', 2, 2, '课间奔跑，提醒后改正', 8, 'not_required', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(1, 1, 3, NULL, 1, 'home', 'award', 6, 6, '家庭阅读 30 分钟', NULL, 'not_required', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(1, 2, 2, 1, 1, 'school', 'award', 5, 5, '主动帮助同学整理书包', 4, 'not_required', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(1, 3, 2, 1, 1, 'school', 'award', 3, 3, '晨读声音洪亮', 2, 'not_required', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(1, 4, 2, 1, 1, 'school', 'award', 5, 5, '小组合作表现突出', 5, 'not_required', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(1, 5, 2, 1, 1, 'school', 'deduct', 3, 3, '忘带作业', 9, 'not_required', DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(1, 6, 2, 1, 1, 'school', 'award', 3, 3, '值日认真', 7, 'not_required', DATE_SUB(NOW(), INTERVAL 50 MINUTE)),
(1, 7, 2, 1, 1, 'school', 'award', 2, 2, '坐姿端正', 6, 'not_required', DATE_SUB(NOW(), INTERVAL 45 MINUTE)),
(1, 8, 2, 1, 1, 'school', 'award', 5, 5, '主动分享学习方法', 4, 'not_required', DATE_SUB(NOW(), INTERVAL 40 MINUTE)),
(1, 9, 2, 1, 1, 'school', 'award', 3, 3, '卫生保持良好', 7, 'not_required', DATE_SUB(NOW(), INTERVAL 35 MINUTE)),
(1, 10, 2, 1, 1, 'school', 'award', 5, 5, '课堂展示优秀', 3, 'not_required', DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(1, 3, 5, 2, 1, 'school', 'deduct', 2, 0, '操场排队插队', 8, 'pending', DATE_SUB(NOW(), INTERVAL 20 MINUTE));

INSERT INTO point_reviews (transaction_id, status)
SELECT id, 'pending'
FROM point_transactions
WHERE student_id = 3
  AND operator_user_id = 5
  AND review_status = 'pending'
ORDER BY id DESC
LIMIT 1;

INSERT INTO rewards (school_id, reward_scope, owner_parent_id, name, cost, enabled) VALUES
(1, 'school', NULL, '升旗仪式举牌', 20, 1),
(1, 'school', NULL, '图书角管理员', 30, 1),
(1, 'school', NULL, '午间故事分享人', 40, 1),
(1, 'home', 1, '选一本不超过 30 元的书', 80, 1),
(1, 'home', 1, '周末公园半日游', 120, 1),
(1, 'home', 2, '选择一次晚餐菜单', 30, 1),
(1, 'home', 2, '选一件不超过 20 元的玩具', 100, 1);

INSERT INTO reward_redemptions (reward_id, student_id, requester_user_id, cost, status, created_at) VALUES
(1, 4, 2, 50, 'completed', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, 1, 2, 20, 'pending', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(4, 1, 3, 80, 'pending', DATE_SUB(NOW(), INTERVAL 2 HOUR));

INSERT INTO virtual_assets (id, school_id, asset_type, name, metadata_json) VALUES
(1, 1, 'avatar_style', '阳光校服形象', JSON_OBJECT('requiredGrowth', 100)),
(2, 1, 'pet', '云朵小伙伴', JSON_OBJECT('requiredGrowth', 200)),
(3, 1, 'pet_item', '星星饼干', JSON_OBJECT('growthDelta', 10));

INSERT INTO student_assets (student_id, asset_id) VALUES
(1, 1),
(4, 1),
(4, 2),
(10, 1);

INSERT INTO pets (student_id, asset_id, level_value, growth_value, active) VALUES
(4, 2, 2, 45, 1);

INSERT INTO pet_growth_events (pet_id, delta_value, reason)
SELECT id, 10, '积分兑换星星饼干'
FROM pets
WHERE student_id = 4
LIMIT 1;
