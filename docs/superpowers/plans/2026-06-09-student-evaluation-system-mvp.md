# 学生评价系统 MVP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一个适合 2c2g 腾讯云单机部署的学生评价系统 MVP，覆盖学校/班级管理、老师学校分、家长家庭分、奖励兑换、班级大屏，并为形象和宠物系统预留数据扩展。

**Architecture:** 使用轻量前后端分离架构：Vue 3 + Vite 构建静态前端并打包进 Nginx Docker 镜像；Java 17 + Spring Boot 3 提供单体后端 API 并打包成 Docker 镜像；MySQL 8 作为 1Panel 管理的数据库容器；MyBatis Plus 负责数据访问。积分流水是事实来源，账户余额是查询汇总；所有角色、班级、家长绑定权限都在后端 API 层校验。

**Tech Stack:** Java 17, Spring Boot 3, Maven, MySQL 8, MyBatis Plus, Flyway, JUnit 5, Vue 3, Vite, TypeScript, Element Plus, Vant, Vitest, Playwright, Nginx, Docker, Docker Compose, 1Panel.

---

## 系统描述（供界面设计生成使用）

这是一个面向中小学的学生评价系统，以学校为单位，精确到班级、学生和座位。系统包含 Web 管理端、班级大屏 Dashboard、老师移动 H5、家长移动 H5。前端使用 Vue 3，管理端优先使用 Element Plus 组件，移动 H5 优先使用 Vant 组件。

Web 管理端用于维护学校、年级、班级、老师、学生、家长绑定、评价规则和奖励配置，风格应偏实用、高信息密度、清晰可靠。班级大屏是核心视觉页面：左侧展示真实教室座位图，每个座位卡显示学生姓名、今日或本周行为净分、成长阶段或宠物状态预留位；右侧展示今日积分动态、跨班扣分待审核、班内排行榜和奖励兑换动态。点击座位进入学生详情。

老师移动端用于快速给学生加减学校分、选择预制评价类型、手动输入分值和理由、处理跨班扣分审核。交互要非常快，常用加分一到两次点击完成，扣分必须填写理由。

家长移动端用于查看孩子的学校评价原因、学校成长值、学校可用分、家庭可用分；家长可以给孩子加减家庭分，设置家庭奖励并兑换。家庭分独立于学校成长值，不参与学校排行。

积分模型中，学校成长值只累计正向学校加分，不因扣分或兑换减少，用于后续形象和宠物解锁；学校可用分可被扣分和奖励兑换消耗，最低为 0；学校行为净分用于班内排行，可以为负。家庭分是单独维度，只用于家庭奖励。

视觉风格建议温暖、清晰、有校园感，但不要幼稚。系统未来一定会做宠物和形象系统，因此第一版界面中要自然预留成长阶段、形象资格、宠物资格或宠物状态入口，但不需要完整宠物玩法。

## 前端设计基准

所有前端页面必须以 `/Users/profile/ai-edu/docs/design/happy_campus/DESIGN.md` 和同目录下设计稿为准：

- `/Users/profile/ai-edu/docs/design/后台管理/后台管理.html` 与 `.png`：Web 管理端视觉基准。
- `/Users/profile/ai-edu/docs/design/大屏/大屏.html` 与 `.png`：班级大屏视觉基准。
- `/Users/profile/ai-edu/docs/design/教师移动端/教师移动端.html` 与 `.png`：老师移动 H5 视觉基准。
- `/Users/profile/ai-edu/docs/design/家长移动端/家长移动端.html` 与 `.png`：家长移动 H5 视觉基准。
- `/Users/profile/ai-edu/docs/design/抽屉/抽屉.html` 与 `.png`：学生详情抽屉视觉基准。

Happy Campus 的核心设计要求：

- 色彩使用 `DESIGN.md` 中定义的 warm surface、Joyful Blue、Sunny Cyan、Playful Yellow 等 token。
- 字体使用 Plus Jakarta Sans；中文兜底使用系统无衬线字体。
- 卡片、弹窗、按钮、输入框使用大圆角和 pill-shaped 风格。
- 卡片使用 24px 到 32px 圆角、2px 柔和描边，不使用冷硬后台风格。
- 按钮最小高度 48px，并保留 “soft plump” 按压感。
- 管理端可以信息密度更高，但仍必须保留 Happy Campus 的温暖背景、圆角、图标与徽章风格。
- 移动端优先使用 Vant 组件，但需要通过主题变量改造成 Happy Campus 风格，不直接使用默认 Vant 视觉。
- 管理端优先使用 Element Plus 组件，但需要通过主题变量改造成 Happy Campus 风格，不直接使用默认 Element Plus 视觉。

实现时不允许凭空重设计页面；如设计稿与业务计划有差异，应优先保持设计稿布局和视觉，再在组件中补齐必要业务字段。

## 2c2g 部署约束

目标服务器只有 2 核 2GB 内存，因此第一版必须保持单机轻部署：

- 后端只部署一个 Spring Boot API 容器。
- 后端容器 JVM 启动参数建议：`-Xms256m -Xmx512m -XX:+UseSerialGC`。
- MySQL 使用单实例，先不引入 Redis、MQ、Elasticsearch、微服务网关。
- 前端使用 Vite 静态构建，由 Nginx 容器托管，不使用 SSR。
- 班级大屏使用 API 轮询或手动刷新，不引入 WebSocket 基础设施。
- 定时统计可以先用同步查询和轻量定时任务，不引入独立任务服务。
- 生产部署使用 1Panel 的容器编排能力导入 `docker-compose.prod.yml`，不使用 systemd 管理业务进程。

## 文件结构

计划创建如下结构：

```text
/Users/profile/ai-edu/
  README.md
  docker-compose.yml
  docker-compose.prod.yml
  deploy/
    nginx.conf
  backend/
    Dockerfile
    pom.xml
    src/main/java/com/aiedu/
      AiEduApplication.java
      common/
      auth/
      school/
      classroom/
      point/
      reward/
      growth/
    src/main/resources/
      application.yml
      db/migration/
    src/test/java/com/aiedu/
  frontend/
    Dockerfile
    package.json
    vite.config.ts
    src/
      main.ts
      app/
      api/
      styles/design-tokens.css
      features/admin/
      features/dashboard/
      features/teacher/
      features/parent/
      styles/
```

职责边界：

- `backend/common`：统一响应、异常、分页、审计上下文。
- `backend/auth`：简化登录身份、角色解析、权限注解。
- `backend/school`：学校、年级、用户、老师、学生、家长资料。
- `backend/classroom`：班级、班主任/任课老师、学生分班、家长绑定、座位表。
- `backend/point`：积分规则、积分流水、积分账户、跨班扣分审核、班内排行。
- `backend/reward`：学校奖励、家庭奖励、兑换和取消返还。
- `backend/growth`：成长阶段、虚拟资产、宠物预留表和查询。
- `frontend/features/admin`：Web 管理端。
- `frontend/features/dashboard`：班级大屏。
- `frontend/features/teacher`：老师移动 H5。
- `frontend/features/parent`：家长移动 H5。

## Task 1: 初始化轻量单体项目

**Files:**
- Create: `/Users/profile/ai-edu/backend/pom.xml`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/AiEduApplication.java`
- Create: `/Users/profile/ai-edu/backend/src/main/resources/application.yml`
- Create: `/Users/profile/ai-edu/frontend/package.json`
- Create: `/Users/profile/ai-edu/frontend/vite.config.ts`
- Create: `/Users/profile/ai-edu/frontend/src/main.ts`
- Create: `/Users/profile/ai-edu/frontend/src/styles/design-tokens.css`
- Create: `/Users/profile/ai-edu/docker-compose.yml`

- [ ] **Step 1: 创建 Spring Boot Maven 工程**

Create `/Users/profile/ai-edu/backend/pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.aiedu</groupId>
  <artifactId>ai-edu-backend</artifactId>
  <version>0.1.0</version>
  <packaging>jar</packaging>

  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.1</version>
    <relativePath/>
  </parent>

  <properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.7</mybatis-plus.version>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
      <groupId>com.baomidou</groupId>
      <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
      <version>${mybatis-plus.version}</version>
    </dependency>
    <dependency>
      <groupId>com.mysql</groupId>
      <artifactId>mysql-connector-j</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-mysql</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springdoc</groupId>
      <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
      <version>2.5.0</version>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>
</project>
```

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/AiEduApplication.java`:

```java
package com.aiedu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiEduApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiEduApplication.class, args);
    }
}
```

Create `/Users/profile/ai-edu/backend/src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: ${MYSQL_URL:jdbc:mysql://localhost:3306/ai_edu?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai}
    username: ${MYSQL_USER:ai_edu}
    password: ${MYSQL_PASSWORD:ai_edu}
  flyway:
    enabled: true
    locations: classpath:db/migration

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
```

- [ ] **Step 2: 创建 Vite 前端工程**

Create `/Users/profile/ai-edu/frontend/package.json`:

```json
{
  "name": "ai-edu-frontend",
  "private": true,
  "version": "0.1.0",
  "type": "module",
  "scripts": {
    "dev": "vite --host 0.0.0.0",
    "build": "tsc && vite build",
    "test": "vitest run",
    "preview": "vite preview --host 0.0.0.0"
  },
  "dependencies": {
    "@vitejs/plugin-vue": "^5.0.5",
    "element-plus": "^2.7.6",
    "vant": "^4.9.1",
    "vue": "^3.4.30",
    "vue-router": "^4.4.0"
  },
  "devDependencies": {
    "@vue/test-utils": "^2.4.6",
    "typescript": "^5.4.5",
    "vite": "^5.3.1",
    "vitest": "^1.6.0"
  }
}
```

Create `/Users/profile/ai-edu/frontend/vite.config.ts`:

```ts
import vue from "@vitejs/plugin-vue";
import { defineConfig } from "vite";

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      "/api": "http://localhost:8080"
    }
  }
});
```

Create `/Users/profile/ai-edu/frontend/src/main.ts`:

```ts
import { createApp } from "vue";
import "./styles/global.css";
import App from "./app/App.vue";

createApp(App).mount("#app");
```

Create `/Users/profile/ai-edu/frontend/src/app/App.vue`:

```vue
<template>
  <main class="app-shell">
    <h1>学生评价系统</h1>
    <p>班级、积分、奖励与成长体系。</p>
  </main>
</template>
```

Create `/Users/profile/ai-edu/frontend/src/styles/global.css`:

```css
@import "./design-tokens.css";

* { box-sizing: border-box; }
body {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  background: var(--hc-background);
  color: var(--hc-on-surface);
}
.app-shell {
  min-height: 100vh;
  padding: 32px;
}
```

Create `/Users/profile/ai-edu/frontend/src/styles/design-tokens.css`:

```css
:root {
  --hc-surface: #fbfaee;
  --hc-surface-container-lowest: #ffffff;
  --hc-surface-container-low: #f5f4e8;
  --hc-surface-container: #efeee3;
  --hc-surface-container-high: #e9e9dd;
  --hc-surface-container-highest: #e4e3d7;
  --hc-background: #fbfaee;
  --hc-on-surface: #1b1c15;
  --hc-on-surface-variant: #424752;
  --hc-outline: #727783;
  --hc-outline-variant: #c2c6d4;
  --hc-primary: #004790;
  --hc-primary-container: #1a5fb4;
  --hc-on-primary: #ffffff;
  --hc-secondary: #006780;
  --hc-secondary-container: #5ed8ff;
  --hc-tertiary: #5c4400;
  --hc-tertiary-container: #7a5b00;
  --hc-error: #ba1a1a;
  --hc-error-container: #ffdad6;
  --hc-yellow: #ffd166;
  --hc-cyan: #4cc9f0;
  --hc-radius-sm: 8px;
  --hc-radius-md: 24px;
  --hc-radius-lg: 32px;
  --hc-radius-xl: 48px;
  --hc-radius-full: 9999px;
  --hc-space-xs: 4px;
  --hc-space-sm: 12px;
  --hc-space-md: 24px;
  --hc-space-lg: 48px;
  --hc-space-xl: 80px;
  --hc-border-soft: 2px solid color-mix(in srgb, var(--hc-primary) 10%, transparent);
  --hc-shadow-plump: 0 4px 10px rgb(0 0 0 / 10%);
  --hc-font: "Plus Jakarta Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
}
```

- [ ] **Step 3: 创建本地 MySQL**

Create `/Users/profile/ai-edu/docker-compose.yml`:

```yaml
services:
  mysql:
    image: mysql:8.4
    ports:
      - "3306:3306"
    environment:
      MYSQL_DATABASE: ai_edu
      MYSQL_USER: ai_edu
      MYSQL_PASSWORD: ai_edu
      MYSQL_ROOT_PASSWORD: ai_edu_root
    command:
      - --character-set-server=utf8mb4
      - --collation-server=utf8mb4_unicode_ci
      - --innodb-buffer-pool-size=256M
    volumes:
      - mysql_data:/var/lib/mysql
volumes:
  mysql_data:
```

- [ ] **Step 4: 验证脚手架**

Run:

```bash
cd /Users/profile/ai-edu
docker compose up -d mysql
cd backend && mvn test
cd ../frontend && npm install && npm run build
```

Expected:

```text
Spring Boot tests pass.
Vite build completes.
```

- [ ] **Step 5: Commit**

```bash
git add backend frontend docker-compose.yml
git commit -m "chore: initialize java and vite stack"
```

## Task 2: 建立数据库表与种子数据

**Files:**
- Create: `/Users/profile/ai-edu/backend/src/main/resources/db/migration/V1__initial_schema.sql`
- Create: `/Users/profile/ai-edu/backend/src/main/resources/db/migration/V2__seed_demo_data.sql`

- [ ] **Step 1: 创建核心表结构**

Create `/Users/profile/ai-edu/backend/src/main/resources/db/migration/V1__initial_schema.sql`:

```sql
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
```

- [ ] **Step 2: 创建演示数据**

Create `/Users/profile/ai-edu/backend/src/main/resources/db/migration/V2__seed_demo_data.sql`:

```sql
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
```

- [ ] **Step 3: 验证迁移**

Run:

```bash
cd /Users/profile/ai-edu
docker compose up -d mysql
cd backend
mvn test
```

Expected:

```text
Flyway migration completes.
Application context starts.
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/resources/db/migration
git commit -m "feat: add mysql schema and seed data"
```

## Task 3: 实现后端通用基础与健康检查

**Files:**
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/ApiResponse.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/BusinessException.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/GlobalExceptionHandler.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/HealthController.java`
- Create: `/Users/profile/ai-edu/backend/src/test/java/com/aiedu/common/HealthControllerTest.java`

- [ ] **Step 1: 写健康检查测试**

Create `/Users/profile/ai-edu/backend/src/test/java/com/aiedu/common/HealthControllerTest.java`:

```java
package com.aiedu.common;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HealthControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Test
    void healthReturnsOk() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ok"));
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn -Dtest=HealthControllerTest test
```

Expected:

```text
FAIL because /api/health is not implemented.
```

- [ ] **Step 3: 实现通用响应和健康检查**

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/ApiResponse.java`:

```java
package com.aiedu.common;

public record ApiResponse<T>(boolean success, T data, String message) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, "");
    }

    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, null, message);
    }
}
```

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/BusinessException.java`:

```java
package com.aiedu.common;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
```

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/GlobalExceptionHandler.java`:

```java
package com.aiedu.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleBusinessException(BusinessException exception) {
        return ApiResponse.fail(exception.getMessage());
    }
}
```

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/common/HealthController.java`:

```java
package com.aiedu.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    @GetMapping
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok(Map.of("status", "ok"));
    }
}
```

- [ ] **Step 4: 验证**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn -Dtest=HealthControllerTest test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/aiedu/common backend/src/test/java/com/aiedu/common
git commit -m "feat: add backend common response and health check"
```

## Task 4: 实现积分计算核心

**Files:**
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointAccountSnapshot.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointCalculationResult.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointCalculator.java`
- Create: `/Users/profile/ai-edu/backend/src/test/java/com/aiedu/point/PointCalculatorTest.java`

- [ ] **Step 1: 写积分规则测试**

Create `/Users/profile/ai-edu/backend/src/test/java/com/aiedu/point/PointCalculatorTest.java`:

```java
package com.aiedu.point;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointCalculatorTest {
    @Test
    void schoolAwardIncreasesGrowthAndAvailableSchoolPoints() {
        PointCalculationResult result = PointCalculator.apply(
                new PointAccountSnapshot(10, 3, 0),
                "school",
                "award",
                5
        );

        assertThat(result.schoolGrowthValue()).isEqualTo(15);
        assertThat(result.availableSchoolPoints()).isEqualTo(8);
        assertThat(result.availableHomePoints()).isEqualTo(0);
        assertThat(result.appliedValue()).isEqualTo(5);
    }

    @Test
    void schoolDeductionDoesNotReduceGrowthAndDoesNotGoBelowZero() {
        PointCalculationResult result = PointCalculator.apply(
                new PointAccountSnapshot(10, 3, 0),
                "school",
                "deduct",
                5
        );

        assertThat(result.schoolGrowthValue()).isEqualTo(10);
        assertThat(result.availableSchoolPoints()).isEqualTo(0);
        assertThat(result.appliedValue()).isEqualTo(3);
    }

    @Test
    void homeAwardDoesNotAffectSchoolGrowth() {
        PointCalculationResult result = PointCalculator.apply(
                new PointAccountSnapshot(10, 0, 2),
                "home",
                "award",
                7
        );

        assertThat(result.schoolGrowthValue()).isEqualTo(10);
        assertThat(result.availableHomePoints()).isEqualTo(9);
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn -Dtest=PointCalculatorTest test
```

Expected:

```text
Compilation failure because PointCalculator does not exist.
```

- [ ] **Step 3: 实现积分计算**

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointAccountSnapshot.java`:

```java
package com.aiedu.point;

public record PointAccountSnapshot(
        int schoolGrowthValue,
        int availableSchoolPoints,
        int availableHomePoints
) {}
```

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointCalculationResult.java`:

```java
package com.aiedu.point;

public record PointCalculationResult(
        int schoolGrowthValue,
        int availableSchoolPoints,
        int availableHomePoints,
        int appliedValue
) {}
```

Create `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointCalculator.java`:

```java
package com.aiedu.point;

import com.aiedu.common.BusinessException;

public final class PointCalculator {
    private PointCalculator() {}

    public static PointCalculationResult apply(
            PointAccountSnapshot account,
            String scope,
            String direction,
            int value
    ) {
        if (value <= 0) {
            throw new BusinessException("积分值必须大于 0");
        }

        if ("school".equals(scope) && "award".equals(direction)) {
            return new PointCalculationResult(
                    account.schoolGrowthValue() + value,
                    account.availableSchoolPoints() + value,
                    account.availableHomePoints(),
                    value
            );
        }

        if ("school".equals(scope) && "deduct".equals(direction)) {
            int applied = Math.min(account.availableSchoolPoints(), value);
            return new PointCalculationResult(
                    account.schoolGrowthValue(),
                    account.availableSchoolPoints() - applied,
                    account.availableHomePoints(),
                    applied
            );
        }

        if ("home".equals(scope) && "award".equals(direction)) {
            return new PointCalculationResult(
                    account.schoolGrowthValue(),
                    account.availableSchoolPoints(),
                    account.availableHomePoints() + value,
                    value
            );
        }

        if ("home".equals(scope) && "deduct".equals(direction)) {
            int applied = Math.min(account.availableHomePoints(), value);
            return new PointCalculationResult(
                    account.schoolGrowthValue(),
                    account.availableSchoolPoints(),
                    account.availableHomePoints() - applied,
                    applied
            );
        }

        throw new BusinessException("不支持的积分类型或方向");
    }
}
```

- [ ] **Step 4: 验证**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn -Dtest=PointCalculatorTest test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/aiedu/point backend/src/test/java/com/aiedu/point
git commit -m "feat: add point calculation core"
```

## Task 5: 实现学校、班级、座位与绑定 API

**Files:**
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/school/SchoolController.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/classroom/ClassroomController.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/classroom/ClassroomService.java`
- Create: `/Users/profile/ai-edu/backend/src/test/java/com/aiedu/classroom/ClassroomServiceTest.java`

- [ ] **Step 1: 写班级服务测试**

Test cases:

```java
class ClassroomServiceTest {
    @Test void assignStudentToClass();
    @Test void assignHeadTeacherToClass();
    @Test void createSeatLayoutAndAssignStudent();
    @Test void rejectDuplicateSeatAssignment();
    @Test void bindParentToStudent();
    @Test void allowOneParentToBindMultipleStudents();
}
```

Each test must insert records into MySQL test database, call `ClassroomService`, then assert the expected row exists or the expected `BusinessException` is thrown.

- [ ] **Step 2: 实现 API**

Create endpoints:

```text
GET /api/classes
GET /api/classes/{classId}
POST /api/classes/{classId}/teachers
POST /api/classes/{classId}/students
POST /api/classes/{classId}/seat-layout
PUT /api/classes/{classId}/seats
POST /api/students/{studentId}/parent-bindings
```

Response should use `ApiResponse`.

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn -Dtest=ClassroomServiceTest test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/aiedu/school backend/src/main/java/com/aiedu/classroom backend/src/test/java/com/aiedu/classroom
git commit -m "feat: add classroom and binding api"
```

## Task 6: 实现积分流水与跨班审核 API

**Files:**
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointController.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/PointService.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/dto/CreatePointRequest.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/point/dto/PointSummaryResponse.java`
- Create: `/Users/profile/ai-edu/backend/src/test/java/com/aiedu/point/PointServiceTest.java`

- [ ] **Step 1: 写积分服务测试**

Test cases:

```java
class PointServiceTest {
    @Test void sameClassTeacherAwardTakesEffectImmediately();
    @Test void crossClassTeacherAwardTakesEffectImmediately();
    @Test void crossClassTeacherDeductionCreatesPendingReview();
    @Test void approvedDeductionUpdatesAvailableSchoolPoints();
    @Test void rejectedDeductionDoesNotUpdateBalance();
    @Test void parentHomeAwardRespectsWeeklyLimit();
    @Test void parentCannotCreateHomePointForUnboundStudent();
}
```

Each test must assert both `point_transactions` and `student_point_accounts`.

- [ ] **Step 2: 实现 API**

Create endpoints:

```text
POST /api/points/transactions
GET /api/points/students/{studentId}/summary
GET /api/points/students/{studentId}/transactions
GET /api/points/reviews/pending
POST /api/points/reviews/{reviewId}/approve
POST /api/points/reviews/{reviewId}/reject
GET /api/points/classes/{classId}/ranking
```

`POST /api/points/transactions` request:

```json
{
  "operatorUserId": 2,
  "studentId": 1,
  "scope": "school",
  "direction": "award",
  "value": 5,
  "reason": "上课举手",
  "ruleId": 1
}
```

Response:

```json
{
  "success": true,
  "data": {
    "transactionId": 1001,
    "reviewStatus": "not_required",
    "schoolGrowthValue": 5,
    "availableSchoolPoints": 5,
    "availableHomePoints": 0
  },
  "message": ""
}
```

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn -Dtest=PointServiceTest test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/aiedu/point backend/src/test/java/com/aiedu/point
git commit -m "feat: add point transaction and review api"
```

## Task 7: 实现奖励兑换 API

**Files:**
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/reward/RewardController.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/reward/RewardService.java`
- Create: `/Users/profile/ai-edu/backend/src/main/java/com/aiedu/reward/dto/CreateRewardRequest.java`
- Create: `/Users/profile/ai-edu/backend/src/test/java/com/aiedu/reward/RewardServiceTest.java`

- [ ] **Step 1: 写奖励服务测试**

Test cases:

```java
class RewardServiceTest {
    @Test void redeemSchoolRewardDeductsAvailableSchoolPoints();
    @Test void redeemHomeRewardDeductsAvailableHomePoints();
    @Test void redeemSchoolRewardDoesNotReduceGrowthValue();
    @Test void rejectRedemptionWhenBalanceIsInsufficient();
    @Test void cancelRedemptionReturnsPoints();
}
```

- [ ] **Step 2: 实现 API**

Create endpoints:

```text
GET /api/rewards?scope=school
POST /api/rewards
POST /api/rewards/{rewardId}/redeem
POST /api/redemptions/{redemptionId}/complete
POST /api/redemptions/{redemptionId}/cancel
```

Rules:

- 管理员创建学校奖励。
- 家长只能为已绑定孩子创建家庭奖励。
- 兑换立即扣对应可用分。
- 取消兑换默认返还积分，并保留兑换状态。

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn -Dtest=RewardServiceTest test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/aiedu/reward backend/src/test/java/com/aiedu/reward
git commit -m "feat: add reward redemption api"
```

## Task 8: 实现前端 API 客户端与路由骨架

**Files:**
- Create: `/Users/profile/ai-edu/frontend/src/api/http.ts`
- Create: `/Users/profile/ai-edu/frontend/src/app/App.vue`
- Create: `/Users/profile/ai-edu/frontend/src/app/routes.ts`
- Modify: `/Users/profile/ai-edu/frontend/src/main.ts`

- [ ] **Step 1: 写 API 客户端**

Create `/Users/profile/ai-edu/frontend/src/api/http.ts`:

```ts
const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "/api";

export async function apiGet<T>(path: string): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`);
  const body = await response.json();
  if (!body.success) throw new Error(body.message || "请求失败");
  return body.data as T;
}

export async function apiPost<T>(path: string, data?: unknown): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data ?? {})
  });
  const body = await response.json();
  if (!body.success) throw new Error(body.message || "请求失败");
  return body.data as T;
}
```

- [ ] **Step 2: 创建路由骨架**

Routes:

```text
/admin
/dashboard/classes/:classId
/teacher
/teacher/classes/:classId
/parent
```

Each route initially renders its page title and a loading state connected to the API client.

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/frontend
npm run build
```

Expected:

```text
Vite build completes.
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/api frontend/src/app frontend/src/main.ts
git commit -m "feat: add frontend api client and routes"
```

## Task 9: 实现班级大屏

**Files:**
- Create: `/Users/profile/ai-edu/frontend/src/features/dashboard/ClassDashboard.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/dashboard/SeatMap.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/dashboard/ActivityPanel.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/dashboard/ClassDashboard.spec.ts`

**Design reference:**
- `/Users/profile/ai-edu/docs/design/大屏/大屏.html`
- `/Users/profile/ai-edu/docs/design/大屏/大屏.png`
- `/Users/profile/ai-edu/docs/design/抽屉/抽屉.html`
- `/Users/profile/ai-edu/docs/design/抽屉/抽屉.png`

- [ ] **Step 1: 写组件测试**

Test cases:

```ts
describe("ClassDashboard", () => {
  it("renders seat cards with student names");
  it("renders today activity, pending reviews, ranking, and redemptions");
  it("shows growth or pet reserved status on seat cards");
  it("handles empty seat layout");
});
```

- [ ] **Step 2: 实现大屏布局**

Layout:

- 左侧座位图，占页面主要空间。
- 右侧动态侧栏，包含今日动态、待审核、班内排行、兑换动态。
- 座位卡展示姓名、今日或本周净分、成长/宠物状态。
- 点击座位打开学生详情抽屉。
- 视觉必须贴合 `大屏.png` 的 Happy Campus 圆角、色彩、卡片和动态侧栏风格。
- 学生详情抽屉必须贴合 `抽屉.png` 的布局和视觉层级。

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/frontend
npm test -- ClassDashboard.spec.ts
npm run build
```

Expected:

```text
Dashboard tests pass.
Build completes.
Manual screenshot comparison against docs/design/大屏/大屏.png is acceptable.
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/features/dashboard
git commit -m "feat: add class dashboard"
```

## Task 10: 实现老师移动 H5

**Files:**
- Create: `/Users/profile/ai-edu/frontend/src/features/teacher/TeacherHome.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/teacher/TeacherClassPage.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/teacher/PointEntryPanel.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/teacher/ReviewList.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/teacher/TeacherH5.spec.ts`

**Design reference:**
- `/Users/profile/ai-edu/docs/design/教师移动端/教师移动端.html`
- `/Users/profile/ai-edu/docs/design/教师移动端/教师移动端.png`

- [ ] **Step 1: 写组件测试**

Test cases:

```ts
describe("Teacher H5", () => {
  it("shows teacher classes and pending review count");
  it("opens point entry for a selected student");
  it("requires a reason for deduction");
  it("submits award with selected rule default value");
  it("shows approve and reject actions for pending reviews");
});
```

- [ ] **Step 2: 实现页面**

Teacher routes:

```text
/teacher
/teacher/classes/:classId
```

Primary interactions:

- 班级列表。
- 学生搜索。
- 学生列表与座位视图切换。
- 常用加分按钮。
- 扣分理由输入。
- 待审核通过/拒绝。
- 视觉必须贴合 `教师移动端.png` 的移动端卡片、按钮、底部/顶部结构和 Vant 主题改造风格。

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/frontend
npm test -- TeacherH5.spec.ts
npm run build
```

Expected:

```text
Teacher H5 tests pass.
Build completes.
Manual screenshot comparison against docs/design/教师移动端/教师移动端.png is acceptable.
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/features/teacher
git commit -m "feat: add teacher mobile h5"
```

## Task 11: 实现家长移动 H5

**Files:**
- Create: `/Users/profile/ai-edu/frontend/src/features/parent/ParentHome.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/parent/SchoolRecords.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/parent/HomePoints.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/parent/HomeRewards.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/parent/ParentH5.spec.ts`

**Design reference:**
- `/Users/profile/ai-edu/docs/design/家长移动端/家长移动端.html`
- `/Users/profile/ai-edu/docs/design/家长移动端/家长移动端.png`

- [ ] **Step 1: 写组件测试**

Test cases:

```ts
describe("Parent H5", () => {
  it("shows school growth value, available school points, and available home points");
  it("shows teacher school point reasons as read-only records");
  it("shows remaining weekly home award quota");
  it("allows parent to create home reward");
  it("redeems home reward with available home points");
  it("switches between multiple bound children");
});
```

- [ ] **Step 2: 实现页面**

Parent route:

```text
/parent
```

Sections:

- 孩子切换。
- 孩子积分概览。
- 学校评价记录，只读。
- 家庭积分加减表单。
- 家庭奖励配置与兑换。
- 视觉必须贴合 `家长移动端.png` 的孩子首页、积分卡、记录列表和家庭奖励风格。

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/frontend
npm test -- ParentH5.spec.ts
npm run build
```

Expected:

```text
Parent H5 tests pass.
Build completes.
Manual screenshot comparison against docs/design/家长移动端/家长移动端.png is acceptable.
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/features/parent
git commit -m "feat: add parent mobile h5"
```

## Task 12: 实现 Web 管理端

**Files:**
- Create: `/Users/profile/ai-edu/frontend/src/features/admin/AdminShell.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/admin/ClassManagement.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/admin/EvaluationRules.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/admin/RewardManagement.vue`
- Create: `/Users/profile/ai-edu/frontend/src/features/admin/AdminWeb.spec.ts`

**Design reference:**
- `/Users/profile/ai-edu/docs/design/后台管理/后台管理.html`
- `/Users/profile/ai-edu/docs/design/后台管理/后台管理.png`

- [ ] **Step 1: 写组件测试**

Test cases:

```ts
describe("Admin web", () => {
  it("shows school, class, people, evaluation, and reward sections");
  it("renders class management table");
  it("renders evaluation rule configuration");
  it("renders school reward configuration");
});
```

- [ ] **Step 2: 实现管理页面**

Admin route:

```text
/admin
```

Navigation:

```text
学校配置
人员管理
班级管理
评价配置
奖励配置
```

MVP uses manual forms and tables. CSV import can be added after the first trial.
Visual implementation must follow `后台管理.png`, including warm background, rounded navigation, thick soft card borders, friendly icons, and high-clarity table/form layout.

- [ ] **Step 3: 验证**

Run:

```bash
cd /Users/profile/ai-edu/frontend
npm test -- AdminWeb.spec.ts
npm run build
```

Expected:

```text
Admin web tests pass.
Build completes.
Manual screenshot comparison against docs/design/后台管理/后台管理.png is acceptable.
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/features/admin
git commit -m "feat: add admin management pages"
```

## Task 13: Docker 镜像、1Panel 部署配置与端到端验证

**Files:**
- Create: `/Users/profile/ai-edu/backend/Dockerfile`
- Create: `/Users/profile/ai-edu/frontend/Dockerfile`
- Create: `/Users/profile/ai-edu/deploy/nginx.conf`
- Create: `/Users/profile/ai-edu/docker-compose.prod.yml`
- Create: `/Users/profile/ai-edu/docs/runbook.md`
- Create: `/Users/profile/ai-edu/README.md`

- [ ] **Step 1: 创建后端 Dockerfile**

Create `/Users/profile/ai-edu/backend/Dockerfile`:

```dockerfile
FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseSerialGC"
COPY --from=build /workspace/target/ai-edu-backend-0.1.0.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
```

- [ ] **Step 2: 创建前端 Dockerfile**

Create `/Users/profile/ai-edu/frontend/Dockerfile`:

```dockerfile
FROM node:20-alpine AS build
WORKDIR /workspace/frontend
COPY frontend/package*.json ./
RUN if [ -f package-lock.json ]; then npm ci; else npm install; fi
COPY frontend ./
RUN npm run build

FROM nginx:1.27-alpine
COPY --from=build /workspace/frontend/dist /usr/share/nginx/html
COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

- [ ] **Step 3: 创建 Nginx 配置**

Create `/Users/profile/ai-edu/deploy/nginx.conf`:

```nginx
server {
  listen 80;
  server_name _;

  root /usr/share/nginx/html;
  index index.html;

  location /api/ {
    proxy_pass http://api:8080/api/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
  }

  location / {
    try_files $uri /index.html;
  }
}
```

- [ ] **Step 4: 创建 1Panel 生产 Compose**

Create `/Users/profile/ai-edu/docker-compose.prod.yml`:

```yaml
services:
  mysql:
    image: mysql:8.4
    container_name: ai-edu-mysql
    restart: unless-stopped
    environment:
      MYSQL_DATABASE: ai_edu
      MYSQL_USER: ai_edu
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
    command:
      - --character-set-server=utf8mb4
      - --collation-server=utf8mb4_unicode_ci
      - --innodb-buffer-pool-size=256M
      - --max-connections=80
      - --performance-schema=OFF
    volumes:
      - ai_edu_mysql:/var/lib/mysql
    networks:
      - ai_edu_net

  api:
    image: ${API_IMAGE:-ai-edu-api:latest}
    container_name: ai-edu-api
    restart: unless-stopped
    depends_on:
      - mysql
    environment:
      MYSQL_URL: jdbc:mysql://mysql:3306/ai_edu?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
      MYSQL_USER: ai_edu
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
      JAVA_OPTS: -Xms256m -Xmx512m -XX:+UseSerialGC
    networks:
      - ai_edu_net

  web:
    image: ${WEB_IMAGE:-ai-edu-web:latest}
    container_name: ai-edu-web
    restart: unless-stopped
    depends_on:
      - api
    ports:
      - "${WEB_PORT:-8088}:80"
    networks:
      - ai_edu_net

volumes:
  ai_edu_mysql:

networks:
  ai_edu_net:
```

- [ ] **Step 5: 创建运行手册**

Create `/Users/profile/ai-edu/docs/runbook.md`:

```md
# 运行手册

## 本地启动

1. `docker compose up -d mysql`
2. `cd backend && mvn spring-boot:run`
3. `cd frontend && npm install && npm run dev`

## 本地地址

- 前端：http://localhost:5173
- 后端：http://localhost:8080/api/health
- 接口文档：http://localhost:8080/swagger-ui/index.html

## 构建镜像

```bash
docker build -t ai-edu-api:latest ./backend
docker build -t ai-edu-web:latest -f ./frontend/Dockerfile .
```

## 1Panel 部署

1. 在 1Panel 中进入容器编排或应用编排。
2. 上传或粘贴 `docker-compose.prod.yml`。
3. 配置环境变量：
   - `MYSQL_PASSWORD`
   - `MYSQL_ROOT_PASSWORD`
   - `WEB_PORT=8088`
   - `API_IMAGE=ai-edu-api:latest`
   - `WEB_IMAGE=ai-edu-web:latest`
4. 启动编排。
5. 在 1Panel 防火墙或云服务器安全组开放 `WEB_PORT`。
6. 访问 `http://服务器IP:8088`。

## 2c2g 生产建议

- JVM：`-Xms256m -Xmx512m -XX:+UseSerialGC`
- MySQL：`innodb_buffer_pool_size=256M`
- 前端：Vite 构建后由 Nginx 容器托管静态文件
- 不在 2c2g 首版部署 Redis、MQ、搜索引擎或 WebSocket 服务
```

- [ ] **Step 6: 全量验证**

Run:

```bash
cd /Users/profile/ai-edu/backend
mvn test
mvn package
cd ../frontend
npm test
npm run build
cd ..
docker build -t ai-edu-api:latest ./backend
docker build -t ai-edu-web:latest -f ./frontend/Dockerfile .
MYSQL_PASSWORD=ai_edu MYSQL_ROOT_PASSWORD=ai_edu_root docker compose -f docker-compose.prod.yml up -d
curl http://localhost:8088/api/health
```

Expected:

```text
Backend tests pass.
Backend Docker image builds.
Frontend tests pass.
Frontend Docker image builds.
Production Compose starts.
Health endpoint returns success.
Frontend pages visually match docs/design screenshots closely enough for MVP acceptance.
```

Manual visual checks:

```text
/admin 对照 docs/design/后台管理/后台管理.png
/dashboard/classes/1 对照 docs/design/大屏/大屏.png
学生详情抽屉 对照 docs/design/抽屉/抽屉.png
/teacher 对照 docs/design/教师移动端/教师移动端.png
/parent 对照 docs/design/家长移动端/家长移动端.png
```

- [ ] **Step 7: Commit**

```bash
git add backend/Dockerfile frontend/Dockerfile deploy/nginx.conf docker-compose.prod.yml docs/runbook.md README.md
git commit -m "chore: add docker deployment for 1panel"
```

## Self-Review

Spec coverage:

- 学校/班级/座位管理：Task 2, Task 5, Task 12。
- 老师学校分、跨班审核：Task 4, Task 6, Task 10。
- 家长家庭分、查看学校原因：Task 6, Task 11。
- 奖励兑换：Task 7, Task 11。
- 班级大屏：Task 9。
- 班内排行榜：Task 6 ranking endpoint and Task 9 dashboard panel。
- 宠物/形象预留：Task 2 growth and pet reserve tables。
- 2c2g 部署约束：Task 1 MySQL memory setting and Task 13 Docker/1Panel deployment。
- Happy Campus 设计稿落地：前端设计基准 section, Task 1 design tokens, Task 9-12 visual references, Task 13 visual checks。

占位内容检查：

- 计划中没有未填写事项、临时占位或含糊的后补说明。
- 每个任务都有明确文件、命令、预期结果和提交点。

Type consistency:

- 积分作用域统一为 `school` 和 `home`。
- 积分方向统一为 `award` 和 `deduct`。
- 审核状态统一为 `not_required`、`pending`、`approved`、`rejected`。
- 兑换状态统一为 `pending_fulfillment`、`completed`、`cancelled`。
