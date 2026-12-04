# 高校选课系统（WEB 应用开发 实验一）

独立开发的四层 Web 应用：原生前端 + Jakarta Servlet 6.0 + 自编 DAO + 外部 MySQL 数据库。
接口契约版本 v1.1。

## 1. 技术环境

| 项目 | 版本 |
|---|---|
| JDK | 17（编译目标 Java 17） |
| Apache Tomcat | 10.1.62 |
| Servlet | Jakarta Servlet 6.0（`jakarta.servlet.*`） |
| Maven | 3.9.x |
| 前端 | 原生 HTML / CSS / JavaScript + Fetch API |
| 数据库 | MySQL 8.x，独立运行的服务 |
| JDBC 驱动 | `com.mysql:mysql-connector-j:8.4.0`（runtime scope，打包进 WAR） |
| 编码 | UTF-8 |
| WAR / 上下文 | `course-system.war` / `/course-system` |

未使用任何应用框架、ORM、JSON 库、前端框架或 CDN 脚本。

## 2. 目录结构

```
course-system/
├── pom.xml
├── README.md
├── db/
│   ├── init.sql          # 建表 + 统一实验数据
│   └── README.md         # 数据库启动、初始化与连接说明
├── src/main/java/edu/course/
│   ├── controller/
│   │   ├── LoginServlet.java
│   │   ├── CourseServlet.java
│   │   └── Json.java     # 本层内的固定结构 JSON 序列化辅助
│   ├── service/CourseService.java
│   ├── dao/CourseDao.java
│   └── model/{Student,StudentAccount,Course}.java   # 统一公共 Model，原样使用
├── src/main/webapp/
│   ├── index.html
│   ├── courses.html
│   ├── css/style.css
│   └── js/{login,courses}.js
├── view.zip
├── controller.zip
├── service.zip
└── dao.zip
```

## 3. 四层职责

- **View**：登录表单、课程表格、Fetch 调用与错误提示；不保存账号密码，不硬编码课程数据。
- **Controller**：`@WebServlet` 映射、参数校验、Session 管理（1800 秒）、HTTP 状态码与 JSON 响应；
  只通过 `CourseService` 处理业务，不直接调用 DAO 查询方法。
- **Service**：完整匹配学号与密码验证身份、筛选 `remaining > 0` 的课程；不引用 Servlet / Session / HTTP。
- **DAO**：自行编写 JDBC 连接、`PreparedStatement` 参数化查询、结果映射与 try-with-resources 资源释放；
  不实现业务逻辑，不依赖 Service / Controller。

## 4. 数据库初始化与连接

详见 `db/README.md`。要点：

```bash
mysql -u root -p < db/init.sql
```

启动 Tomcat 前设置（密码用占位符，勿提交真实值）：

```powershell
$env:COURSE_DB_URL = "jdbc:mysql://127.0.0.1:3306/course_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:COURSE_DB_USER = "course_app"
$env:COURSE_DB_PASSWORD = "<your-password>"
```

## 5. 构建与部署

```bash
mvn clean package
```

产物：`target/course-system.war`。在 Tomcat 停止时清除旧部署，将 WAR 复制为
`$CATALINA_HOME/webapps/course-system.war`，然后启动 Tomcat。

访问：<http://localhost:8080/course-system/index.html>

## 6. 测试账号与统一数据

| 学号 | 密码 | 姓名 |
|---|---|---|
| 20260001 | demo123 | 张三 |
| 20260002 | demo456 | 李四 |

课程：CS001（Web应用开发，15）、CS002（计算机网络，8）、CS003（数据库原理，0）、
CS004（操作系统，20）。可选课程 API 只返回 CS001、CS002、CS004，顺序固定。

## 7. API 简介

- `POST /course-system/api/login`
  - `application/x-www-form-urlencoded; charset=UTF-8`，参数 `studentId`、`password` 各一次且非空白。
  - 200 `SUCCESS`；401 `INVALID_CREDENTIALS`；400 `INVALID_PARAMETER`；500 `INTERNAL_ERROR`。
  - 成功时旧 Session 失效、建立新 Session 并写入 `studentId`，有效期 1800 秒。
- `GET /course-system/api/courses`
  - 依赖容器管理的 `JSESSIONID` Cookie；未登录返回 401 `UNAUTHORIZED`。
  - 200 `SUCCESS`，`data` 为 `remaining > 0` 的课程数组；无课程时为空数组。
  - 500 `INTERNAL_ERROR`（含数据库连接/查询失败）。

所有响应 `Content-Type: application/json; charset=UTF-8`，`Cache-Control: no-store`，
顶层字段统一为 `code`、`message`、`data`。JSON 由 Controller 自行序列化，字符串做合法转义，
整数输出为 JSON 数字。

## 8. 已完成测试

在 JDK 17 目标、Tomcat 10.1.62、MySQL 8.0.42 环境下逐项验证：

| 编号 | 场景 | 结果 |
|---|---|---|
| T01 | 20260001 / demo123 登录 | 通过：200 SUCCESS，返回张三 |
| T02 | 20260002 / demo456 登录 | 通过：200 SUCCESS，返回李四 |
| T03 | 正确学号 + 错误密码 | 通过：401 INVALID_CREDENTIALS |
| T04 | 不存在学号登录 | 通过：401 INVALID_CREDENTIALS |
| T05 | 缺少密码 / 空白学号 / 错误 Content-Type | 通过：400 INVALID_PARAMETER |
| T06 | 新会话直接查询课程 | 通过：401 UNAUTHORIZED |
| T07 | 登录后查询课程 | 通过：200，3 条记录，字段与类型符合契约 |
| T08 | 课程过滤与顺序 | 通过：CS003 不存在，CS001/CS002/CS004 顺序正确 |
| T09 | 刷新课程页保留会话 | 通过：有效 Cookie 下无需重复登录 |
| T10 | 清除 Cookie 后刷新课程页 | 通过：401，页面提示并引导回登录页 |
| T11 | 成功后再次错误登录再查课程 | 通过：401，旧会话已失效 |
| T12 | DAO / Service 分层检查 | 通过：DAO 4 门、Service 3 门，Student 无密码 |
| T13 | 干净环境 `mvn clean package` | 通过：BUILD SUCCESS，生成 `target/course-system.war` |
| T14 | CS003 remaining 改为 1 再改回 0 | 通过：CS003 立即出现并再次消失 |
| T15 | 停止数据库后请求 / 恢复 | 通过：500 INTERNAL_ERROR；恢复后 200 |

> 本仓库不包含真实凭证。测试用数据库账号与密码仅为示例，不要提交生产凭据。

## 9. 已知问题

页面样式为满足实验要求的简洁实现，重点在规范与行为正确性，无功能性已知问题。

## 10. 四个独立源码压缩包

仓库根目录的 `view.zip`、`controller.zip`、`service.zip`、`dao.zip` 分别由
`src/main/webapp/`、`src/main/java/edu/course/controller/`、`.../service/`、`.../dao/`
提取，解压后唯一顶层目录分别为 `webapp/`、`controller/`、`service/`、`dao/`，
不含其他层、公共 Model、pom.xml、db/、README 或编译产物。
