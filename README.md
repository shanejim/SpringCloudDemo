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

## Docker 镜像

三个镜像都必须以项目根目录作为构建上下文：

```bash
docker build -f api-gateway/Dockerfile -t forum/api-gateway:1.0.0 .
docker build -f user-service/Dockerfile -t forum/user-service:1.0.0 .
docker build -f content-service/Dockerfile -t forum/content-service:1.0.0 .
```

Dockerfile 使用 Java 21、多阶段构建、Spring Boot 分层 JAR、非 root 用户、健康检查和 JVM 容器内存限制。本地开发不需要运行这些镜像，直接在 IDEA 中启动三个应用，或使用前文的 `./mvnw spring-boot:run` 命令即可。

## GitHub Actions CD 镜像校验

`.github/workflows/cd-image-validation.yml` 提供手动执行的 CD 入口。执行时选择
`uat` 或 `prod`、选择一个服务，并输入 CI 生成的
`yyyyMMddHHmmss-12位Commit SHA` 镜像标签。

工作流会自动完成以下校验：

- 标签格式正确，并且标签中的 Commit SHA 存在于当前仓库；
- 对应 GHCR 镜像存在且当前账号有权读取；
- 镜像同时包含 `linux/amd64` 和 `linux/arm64`；
- 解析镜像不可变 Digest，后续部署应使用 `镜像标签@Digest`，避免标签被覆盖。

请在仓库的 `Settings > Environments` 中创建 `uat` 和 `prod`。可以为 `prod`
配置 Required reviewers，使生产发布必须经过人工审批。当前仓库尚未包含具体运行环境的
Kubernetes、Compose 或远程主机部署配置，因此工作流在环境审批后只生成已校验的部署输入；
接入部署目标时，应让部署步骤使用 `validate` Job 输出的 `image_ref` 和 `image_digest`。

## Jenkins CI 与 Harbor

三个模块使用独立 Pipeline，Jenkins Job 的 `Script Path` 分别设置为：

```text
api-gateway/Jenkinsfile
user-service/Jenkinsfile
content-service/Jenkinsfile
```

Pipeline 会依次检出代码、运行模块的 `clean verify`、构建 Docker 镜像并推送 Harbor。镜像标签格式为 UTC 日期加 Git 短提交号，例如：

```text
harbor.local/forum/user-service:20260723-a1b2c3d4
```

首次运行 Job 前配置以下参数：

- `HARBOR_REGISTRY`：Harbor 域名或 `IP:端口`，不包含协议
- `HARBOR_PROJECT`：Harbor 中已经创建的项目，默认 `forum`
- `HARBOR_CREDENTIALS_ID`：Jenkins Username with password 凭据 ID，默认 `harbor-credentials`

Jenkins Agent 需要安装 Git、Java 21 和 Docker CLI，并有权限访问 Docker daemon。若 Harbor 使用自签名 HTTPS 证书，应将 Harbor CA 安装到 Jenkins Agent 的 Docker 信任目录；若本地 Harbor 仅提供 HTTP，需要在 Agent 的 Docker daemon 中将其配置为 `insecure-registries` 并重启 Docker。不要在 Pipeline 中绕过 TLS 校验。Harbor 项目和机器人账号应预先创建，账号只授予目标项目的镜像推送权限。
