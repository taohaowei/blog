# AGENTS.md

## Cursor Cloud specific instructions

### Project overview

This is a **blogDO** personal blog platform built with Spring Boot 3.1.4 / Java 17 / Thymeleaf / MyBatis-Plus / MySQL / Redis. It is a single-service, server-rendered web application.

### Required external services

| Service | Default address | Notes |
|---------|----------------|-------|
| MySQL 8.x | `localhost:3306` | Database `blog` with tables `t_blog`, `t_blogContext`, `t_user_00`, `t_viewlog` |
| Redis | `localhost:6379` | Stores blog ID counter (`blogId`) and summary image rotation counter (`summaryId`) |

### Starting services

```bash
# Start MySQL
sudo mysqld --user=mysql --daemonize
sudo chmod 755 /var/run/mysqld

# Start Redis
sudo redis-server --daemonize yes
```

### Application configuration

- `application.properties` is git-ignored; copy from `application.properties.simple`:
  ```bash
  cp src/main/resources/application.properties.simple src/main/resources/application.properties
  ```
- Change `server.port` from `80` to `8080` to avoid needing root privileges.
- MySQL root user must have empty password (default in the template).

### Database setup (one-time)

No migration tool is used. Tables must be created manually. Schema is inferred from model classes:
- `t_blog` (id BIGINT PK AUTO_INCREMENT, title, summary, createTime, type, blogType, viewCount, commentCount, context, summaryImg, contextImg)
- `t_blogContext` (id BIGINT PK AUTO_INCREMENT, context LONGTEXT, isMD TINYINT)
- `t_user_00` (id BIGINT PK AUTO_INCREMENT, username, password, realName, sex, email, tel, qq, wechat)
- `t_viewlog` (id BIGINT PK AUTO_INCREMENT, ipAddress, ipMsg, requestURL, params, sessionId, viewTime, visitor, spendTime)

### Build, test, and run commands

All commands use the Maven wrapper (`./mvnw`); no global Maven install is needed.

| Action | Command |
|--------|---------|
| Compile | `./mvnw compile` |
| Test | `./mvnw test` |
| Package | `./mvnw package -DskipTests` |
| Run (dev) | `./mvnw spring-boot:run` |

### Gotchas

- The project targets Java 17 but runs fine on Java 21.
- `spring-boot-devtools` is included; LiveReload is enabled in dev mode.
- Redis keys `blogId` and `summaryId` should be seeded before inserting new blog posts.
- The `useSSL=false&requireSSL=true` combination in the JDBC URL is intentional from the original author; it works with a local MySQL without SSL.
