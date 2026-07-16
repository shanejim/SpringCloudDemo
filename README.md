# Forum Cloud

一个基于 Java 21、Spring Boot 4、Spring Cloud Alibaba、Nacos 与 MySQL 的社区论坛微服务示例。实现注册、登录、帖子列表/详情、发帖和评论。

## 架构

- Nacos：服务注册与配置中心（8848，控制台 `/nacos`）
- `api-gateway`：统一入口与路由（8080），通过 Nacos 发现服务
- `user-service`：用户与 JWT 登录（8081，独立 MySQL）
- `content-service`：帖子与评论（8082，独立 MySQL）

## 本地运行

要求 JDK 21、Maven 3.9+，以及本机已启动的 Nacos 3.x 和 MySQL 8.x。

```bash
./mvnw clean verify
./mvnw -pl user-service spring-boot:run
./mvnw -pl content-service spring-boot:run
./mvnw -pl api-gateway spring-boot:run
```

默认连接信息：

- Nacos：`localhost:8848`，默认按无认证方式连接
- 用户库：`jdbc:mysql://localhost:3306/forum_users`，账号密码 `forum/forum`
- 内容库：`jdbc:mysql://localhost:3306/forum_content`，账号密码 `forum/forum`

启动应用前请手工执行 `sql/` 目录下的初始化脚本。如果你的端口或账号不同，可通过 `NACOS_SERVER_ADDR`、`DB_URL`、`DB_USER`、`DB_PASSWORD` 覆盖。注意两个业务服务分别启动，因此也可以为它们分别设置不同的 `DB_URL`。

## 数据库访问与建表

业务 SQL 使用 MyBatis XML Mapper 实现：Java Mapper 接口只声明方法，SQL 位于各服务的 `src/main/resources/mapper/`。应用不会自动创建或修改表结构，请使用 MySQL 客户端手工初始化：

- 用户库脚本：`mysql -u root -p < sql/forum_users.sql`
- 内容库脚本：`mysql -u root -p < sql/forum_content.sql`

脚本包含 `CREATE DATABASE IF NOT EXISTS` 和 `CREATE TABLE IF NOT EXISTS`，可重复执行。生产环境的后续结构变更应由你单独维护升级 SQL，并在执行前备份数据。

三个应用会分别导入可选配置 `api-gateway.yaml`、`user-service.yaml` 和 `content-service.yaml`（`DEFAULT_GROUP`）；没有创建远端配置时仍可使用本地默认值启动。生产环境必须通过 Nacos 或 `JWT_SECRET` 给两个业务服务配置同一个至少 32 字节的随机密钥。

## API 示例

```bash
curl -X POST http://localhost:8080/api/auth/register -H 'Content-Type: application/json' -d '{"username":"alice","email":"alice@example.com","password":"password123"}'
curl http://localhost:8080/api/posts
curl -X POST http://localhost:8080/api/posts -H 'Content-Type: application/json' -H 'Authorization: Bearer <token>' -d '{"title":"欢迎来到社区","content":"这是第一篇帖子。"}'
curl -X POST http://localhost:8080/api/posts/<post-id>/comments -H 'Content-Type: application/json' -H 'Authorization: Bearer <token>' -d '{"content":"很高兴认识大家！"}'
```

服务遵循 database-per-service、MyBatis XML 显式 SQL、Nacos 注册与外部化配置、无状态 JWT、DTO 校验、统一异常响应、分页上限、Actuator 健康检查等实践。
