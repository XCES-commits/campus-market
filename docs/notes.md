# campus-market 代码整理（阶段一：用户认证模块）

> 整理时间：2026-12-16

## 1. 技术栈

| 组件 | 版本 | 用途 |
|---|---|---|
| JDK | 21 | 语言环境 |
| Spring Boot | 3.3.5 | Web 框架 |
| MyBatis-Plus | 3.5.7 (`mybatis-plus-spring-boot3-starter`) | ORM |
| MySQL | 8.0 | 数据库 |
| spring-security-crypto | 由 Boot 管理 | 仅用 BCryptPasswordEncoder |
| jjwt | 0.12.6 | JWT 生成/解析 |
| Lombok | 由 Boot 管理 | @Data / @Slf4j |
| spring-boot-starter-validation | 由 Boot 管理 | @NotBlank 等参数校验 |

## 2. 运行方式

```bash
# 1. 建库建表
mysql -u root -p < sql/schema.sql

# 2. 配置（本地文件不进 Git）
cp src/main/resources/application.yml.example src/main/resources/application.yml
# 修改 application.yml 里的数据库密码

# 3. 启动
mvn spring-boot:run
# 或 IDEA 运行 CampusMarketApplication

# 4. 健康检查
curl http://localhost:8080/api/ping
```

## 3. 目录结构

```
src/main/java/com/zut/campusmarket/
├── CampusMarketApplication.java   启动类
├── common/
│   ├── Result.java                统一响应 {code,message,data}
│   ├── BusinessException.java     业务异常（带 code）
│   └── GlobalExceptionHandler.java 全局异常处理
├── config/
│   ├── PasswordConfig.java        BCryptPasswordEncoder Bean
│   └── WebConfig.java             注册拦截器 + 白名单
├── controller/
│   ├── AuthController.java        注册 / 登录
│   ├── UserController.java        用户查询 / me
│   └── PingController.java        健康检查
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   └── LoginResponse.java         token + user
├── entity/
│   └── User.java                  对应 users 表
├── interceptor/
│   └── AuthInterceptor.java       校验 Bearer token
├── mapper/
│   └── UserMapper.java            继承 BaseMapper<User>
├── service/
│   └── UserService.java           注册 / 登录业务
└── util/
    └── JwtUtil.java               生成 / 解析 token

src/main/resources/
├── application.yml                （被 .gitignore 忽略，含数据库密码）
└── application.yml.example        配置模板
```

## 4. 请求处理流程

```
HTTP 请求
   │
   ▼
AuthInterceptor.preHandle
   │  1. OPTIONS 直接放行
   │  2. 白名单路径放行（/api/auth/login /api/auth/register /api/ping）
   │  3. 读 Authorization: Bearer <token>
   │  4. 校验并解析 → request.setAttribute("userId", ...)
   ▼
Controller  @RestController
   │  接收 DTO（@Valid 触发参数校验）
   ▼
Service
   │  业务规则：查重、BCrypt、JWT、权限
   ▼
Mapper（MyBatis-Plus BaseMapper）
   │  动态生成 SQL
   ▼
MySQL

异常（任意层）：
BusinessException / 参数校验失败 / JSON 格式错误 / 方法错误 / 路径参数类型错误 / 接口不存在 / 其他未知异常
   → GlobalExceptionHandler 统一转成 Result JSON，HTTP 状态码与 code 对齐
```

## 5. 逐文件要点

### common/Result.java
统一响应格式。

```java
@Data
@AllArgsConstructor
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public static <T> Result<T> ok(T data) { ... "success" ... }
    public static <T> Result<T> fail(int code, String message) { ... }
}
```

### common/BusinessException.java
继承 `RuntimeException`，带业务状态码，如 `new BusinessException(409, "用户名已存在")`。

### common/GlobalExceptionHandler.java
`@RestControllerAdvice`，统一处理 7 类异常：

| 异常 | HTTP | 说明 |
|---|---|---|
| `BusinessException` | 按 code 对应（400/401/404/409…） | 业务错误 |
| `MethodArgumentNotValidException` | 400 | 参数校验失败 |
| `HttpMessageNotReadableException` | 400 | 请求体不是合法 JSON / 缺失 |
| `HttpRequestMethodNotSupportedException` | 405 | 方法不对 |
| `MethodArgumentTypeMismatchException` | 400 | 路径参数类型错，如 /users/abc |
| `NoResourceFoundException` | 404 | 接口不存在 |
| `Exception` | 500 | 兜底，记录日志 `@Slf4j`，不暴露堆栈 |

> 更具体的异常处理器优先于兜底的 `Exception` 处理器，所以 404/405 不会被兜底吃掉。

### entity/User.java

- `@TableName("users")`：对应表名
- `@TableId(type = IdType.AUTO)`：自增主键，insert 后 id 自动回填
- `@JsonIgnore` 标注 `passwordHash`：返回 JSON 时忽略，防止密码哈希泄露
- 驼峰转下划线：`passwordHash → password_hash`、`createdAt → created_at`（注意拼写必须一致）

### mapper/UserMapper.java

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {}
```

继承 `BaseMapper` 自动获得 `insert / selectById / selectList / selectCount / updateById / deleteById` 等。

### dto

- `RegisterRequest`：`@NotBlank` / `@Size` / `@Pattern` 参数校验
- `LoginRequest`：`username`、`password`
- `LoginResponse`：`token` + `User`

### config/PasswordConfig.java

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

### config/WebConfig.java

```java
registry.addInterceptor(authInterceptor)
        .addPathPatterns("/api/**")
        .excludePathPatterns("/api/auth/login", "/api/auth/register", "/api/ping");
```

策略：**默认全保护 + 白名单放行**。

### interceptor/AuthInterceptor.java

- `preHandle` 中读取 `Authorization`，要求 `Bearer ` 前缀
- 解析 token → `userId`、`username` 放进 request attribute
- 缺 token / token 无效 → 抛 `BusinessException(401, ...)`

### util/JwtUtil.java

- 构造时用 `Keys.hmacShaKeyFor(secret.getBytes())` 生成密钥
- `generateToken`：`subject=userId`、`claim("username")`、`iat`、`exp`
- `parseToken`：`Jwts.parser().verifyWith(key).build().parseSignedClaims(token)`
- 当前 secret 长度导致算法为 HS384
- secret 至少 32 字节（HS256 要求）

### service/UserService.java

`register`：
1. `selectCount` 查重，重复抛 `BusinessException(409, "用户名已存在")`
2. `passwordEncoder.encode` 加密
3. `insert`，id 回填
4. 返回 User（passwordHash 被 @JsonIgnore 隐藏）

`login`：
1. `selectOne` 按用户名查
2. 用户不存在或密码错误，统一抛 `401 "用户名或密码错误"`（防用户名枚举）
3. 生成 JWT，返回 `LoginResponse(token, user)`

### controller

- `AuthController`：`POST /api/auth/register`、`POST /api/auth/login`
- `UserController`：`GET /api/users/count`、`GET /api/users/{id}`（不存在 404）、`GET /api/users/me`
- `PingController`：`GET /api/ping`

## 6. 接口清单

| 方法 | 路径 | 是否需登录 | 请求体 | 返回 |
|---|---|---|---|---|
| GET | `/api/ping` | 否 | — | `{msg,time}` |
| POST | `/api/auth/register` | 否 | RegisterRequest | `Result<User>` |
| POST | `/api/auth/login` | 否 | LoginRequest | `Result<LoginResponse>` |
| GET | `/api/users/count` | 是 | — | `Result<Long>` |
| GET | `/api/users/{id}` | 是 | — | `Result<User>`，不存在 404 |
| GET | `/api/users/me` | 是 | — | `Result<User>` |

需要登录的接口请求头：`Authorization: Bearer <token>`

## 7. 数据库表

已建 4 张表（`sql/schema.sql`）：`users`、`items`、`item_images`、`favorites`。
目前只用到 `users`：`id, username, password_hash, nickname, avatar_url, created_at`。

## 8. 关键知识点

1. **分层**：Controller 只接参/返回，Service 写业务，Mapper 操作数据库。
2. **构造器注入**：`private final` 字段 + 构造器，Spring 自动注入。
3. **DTO 与实体分离**：请求体用 DTO + Bean Validation；数据库映射用 Entity。
4. **BCrypt**：每次加密结果不同、不可逆；`matches(明文, 哈希)` 验证。
5. **JWT**：`header.payload.signature`，payload 仅 base64 编码不是加密；无状态；服务器不存 session；无法主动登出。
6. **拦截器 vs 过滤器**：拦截器能拿到 HandlerMethod，适合做接口级权限。
7. **统一响应 + 全局异常**：错误也返回 `Result`，HTTP 状态码与业务 code 对齐。
8. **MyBatis-Plus**：`BaseMapper`、`LambdaQueryWrapper`、驼峰↔下划线、`@TableField` 可强制指定列名。
9. **@JsonIgnore**：只影响 JSON 序列化，不影响入库/查询。
10. **@RequestAttribute**：从 request attribute 取拦截器放进去的 userId。

## 9. 已知可改进项

- 并发注册同名：唯一索引拦截后抛 `DuplicateKeyException`，目前会变 500，可 catch 后转 409
- 注册返回的 `createdAt` 为 null（数据库默认值未回填）
- JWT 无登出/吊销机制（可加黑名单）
- `/api/users/{id}` 任意登录用户可查他人信息（后续可改 VO 只返回公开字段）
- `/api/ping` 返回 Map 而非 Result（有意保持简单）
- 生产环境必须更换 `jwt.secret` 与数据库密码
- 暂无自动化测试

## 10. 提交历史

```
e66ca68 chore: init spring boot project skeleton
1ed10d7 chore: keep local database config out of git
dc560f1 fix: correct createdAt field mapping
3228dcb feat: add user registration with BCrypt
6d57d9d feat: add JWT login
4d5a57a feat: add JWT auth interceptor and /api/users/me
5db4801 fix: unify response format and add fallback exception handlers
```
