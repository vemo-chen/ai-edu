CREATE TABLE schools (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE grades (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  INDEX idx_grades_school (school_id)
);

CREATE TABLE classes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  grade_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  INDEX idx_classes_school (school_id),
  INDEX idx_classes_grade (grade_id)
);

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  role VARCHAR(20) NOT NULL,
  name VARCHAR(50) NOT NULL,
  phone VARCHAR(30),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_users_school_phone (school_id, phone),
  INDEX idx_users_school_role (school_id, role)
);

CREATE TABLE teachers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE
);

CREATE TABLE parents (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE
);

CREATE TABLE students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  student_no VARCHAR(50),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_students_school (school_id)
);

CREATE TABLE class_teachers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  class_id BIGINT NOT NULL,
  teacher_id BIGINT NOT NULL,
  is_head TINYINT(1) NOT NULL DEFAULT 0,
  UNIQUE KEY uk_class_teacher (class_id, teacher_id)
);

CREATE TABLE class_students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  class_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  UNIQUE KEY uk_class_student (class_id, student_id)
);

CREATE TABLE parent_student_bindings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parent_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  bind_code VARCHAR(30),
  active TINYINT(1) NOT NULL DEFAULT 1,
  UNIQUE KEY uk_parent_student (parent_id, student_id)
);

CREATE TABLE seat_layouts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  class_id BIGINT NOT NULL,
  rows_count INT NOT NULL,
  columns_count INT NOT NULL
);

CREATE TABLE seat_assignments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  layout_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  seat_row INT NOT NULL,
  seat_column INT NOT NULL,
  UNIQUE KEY uk_layout_position (layout_id, seat_row, seat_column),
  UNIQUE KEY uk_layout_student (layout_id, student_id)
);

CREATE TABLE point_categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  INDEX idx_point_categories_school (school_id)
);

CREATE TABLE point_rules (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  owner_scope VARCHAR(20) NOT NULL,
  class_id BIGINT,
  name VARCHAR(80) NOT NULL,
  direction VARCHAR(20) NOT NULL,
  default_value INT NOT NULL,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  INDEX idx_point_rules_school_scope (school_id, owner_scope)
);

CREATE TABLE student_point_accounts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL UNIQUE,
  school_growth_value INT NOT NULL DEFAULT 0,
  available_school_points INT NOT NULL DEFAULT 0,
  available_home_points INT NOT NULL DEFAULT 0
);

CREATE TABLE point_transactions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  operator_user_id BIGINT NOT NULL,
  source_class_id BIGINT,
  target_class_id BIGINT,
  point_scope VARCHAR(20) NOT NULL,
  direction VARCHAR(20) NOT NULL,
  value INT NOT NULL,
  applied_value INT NOT NULL,
  reason VARCHAR(255) NOT NULL,
  rule_id BIGINT,
  review_status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_point_tx_student_time (school_id, student_id, created_at)
);

CREATE TABLE point_reviews (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  transaction_id BIGINT NOT NULL UNIQUE,
  reviewer_user_id BIGINT,
  status VARCHAR(20) NOT NULL,
  rejection_reason VARCHAR(255),
  reviewed_at DATETIME
);

CREATE TABLE rewards (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  reward_scope VARCHAR(20) NOT NULL,
  owner_parent_id BIGINT,
  name VARCHAR(100) NOT NULL,
  cost INT NOT NULL,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  INDEX idx_rewards_school_scope (school_id, reward_scope)
);

CREATE TABLE reward_redemptions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  reward_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  requester_user_id BIGINT NOT NULL,
  cost INT NOT NULL,
  status VARCHAR(30) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE growth_stages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  threshold_value INT NOT NULL,
  unlock_key VARCHAR(50) NOT NULL
);

CREATE TABLE virtual_assets (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  school_id BIGINT NOT NULL,
  asset_type VARCHAR(30) NOT NULL,
  name VARCHAR(80) NOT NULL,
  metadata_json JSON
);

CREATE TABLE student_assets (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  acquired_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE pets (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  level_value INT NOT NULL DEFAULT 1,
  growth_value INT NOT NULL DEFAULT 0,
  active TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE pet_growth_events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  pet_id BIGINT NOT NULL,
  delta_value INT NOT NULL,
  reason VARCHAR(255) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
