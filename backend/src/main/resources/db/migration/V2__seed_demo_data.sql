INSERT INTO schools (id, name) VALUES (1, '星河小学');
INSERT INTO grades (id, school_id, name) VALUES (1, 1, '三年级');
INSERT INTO classes (id, school_id, grade_id, name) VALUES (1, 1, 1, '三年级 2 班');

INSERT INTO users (id, school_id, role, name, phone) VALUES
(1, 1, 'admin', '系统管理员', '13800000000'),
(2, 1, 'teacher', '王老师', '13800000001'),
(3, 1, 'parent', '陈晨家长', '13800000002');

INSERT INTO teachers (id, user_id) VALUES (1, 2);
INSERT INTO parents (id, user_id) VALUES (1, 3);
INSERT INTO students (id, school_id, name, student_no) VALUES (1, 1, '陈晨', 'S2026001');

INSERT INTO class_teachers (class_id, teacher_id, is_head) VALUES (1, 1, 1);
INSERT INTO class_students (class_id, student_id) VALUES (1, 1);
INSERT INTO parent_student_bindings (parent_id, student_id, bind_code, active) VALUES (1, 1, 'CC2026', 1);

INSERT INTO seat_layouts (id, class_id, rows_count, columns_count) VALUES (1, 1, 6, 6);
INSERT INTO seat_assignments (layout_id, student_id, seat_row, seat_column) VALUES (1, 1, 1, 1);

INSERT INTO point_categories (id, school_id, name) VALUES (1, 1, '学习类');
INSERT INTO point_rules (school_id, category_id, owner_scope, class_id, name, direction, default_value, enabled)
VALUES (1, 1, 'school', NULL, '上课举手', 'award', 5, 1);

INSERT INTO student_point_accounts (student_id, school_growth_value, available_school_points, available_home_points)
VALUES (1, 0, 0, 0);

INSERT INTO rewards (school_id, reward_scope, owner_parent_id, name, cost, enabled)
VALUES (1, 'school', NULL, '一日班长', 50, 1);

INSERT INTO growth_stages (school_id, name, threshold_value, unlock_key) VALUES
(1, '形象资格', 100, 'avatar'),
(1, '宠物资格', 200, 'pet');
