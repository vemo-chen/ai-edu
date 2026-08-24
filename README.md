# AI Edu Student Evaluation

学生评价系统 MVP，面向学校、班级、老师和家长。当前实现包括班级/座位基础 API、学校分与家庭分、跨班扣分审核、奖励兑换、班级大屏、老师 H5、家长 H5。

## 本地开发

后端默认连接本地 MySQL：

```bash
cd backend
mvn spring-boot:run
```

默认数据库连接：

```text
jdbc:mysql://localhost:3306/ai_edu?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
user=root
password=root
```

前端：

```bash
cd frontend
npm install
npm run dev
```

前端开发服务默认代理 `/api` 到 `http://localhost:8080`。

演示身份见 `docs/demo-accounts.md`。管理端登录账号为 `admin`，密码为 `admin`；登录后默认进入班级大屏。老师端默认使用 `userId=2`，家长端默认使用 `userId=3`，作为移动端直达路由保留。

## 验证

```bash
cd backend
mvn test
```

```bash
cd frontend
npm test
npm run build
```

## 1Panel / Docker 部署

生产编排文件是 `docker-compose.prod.yml`，包含三个容器：

- `ai-edu-web`：Nginx 托管前端静态资源
- `ai-edu-api`：Spring Boot API，JVM 默认限制为 `-Xms256m -Xmx512m -XX:+UseSerialGC`
- `ai-edu-mysql`：MySQL 8.4，buffer pool 默认 256MB

在 1Panel 中导入 `docker-compose.prod.yml` 前，建议设置环境变量：

```bash
MYSQL_PASSWORD=replace_with_strong_password
MYSQL_ROOT_PASSWORD=replace_with_strong_root_password
WEB_PORT=8088
```

部署后访问：

```text
http://服务器IP:8088
```

2c2g 服务器上先不要额外部署 Redis、MQ、Elasticsearch 或 SSR 服务。
