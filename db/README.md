# 数据库初始化说明

## 产品与版本

MySQL 8.x（独立运行的数据库服务，不使用嵌入式数据库）。
JDBC 驱动：`com.mysql:mysql-connector-j:8.4.0`（已在 `pom.xml` 中声明为 runtime scope）。

## 初始化步骤

1. 安装并启动 MySQL 服务，确认本机可通过 `mysql -u root -p` 登录。
2. 执行初始化脚本（按提示输入密码）：

   ```bash
   mysql -u root -p < db/init.sql
   ```

   脚本会创建数据库 `course_system`、数据表 `students` 与 `courses`，并写入统一实验数据。
3. 建议创建仅能访问该库的专用账号（示例，密码请自行替换）：

   ```sql
   CREATE USER 'course_app'@'localhost' IDENTIFIED BY '<your-password>';
   GRANT SELECT ON course_system.* TO 'course_app'@'localhost';
   FLUSH PRIVILEGES;
   ```

4. 以只读账号验证连接：

   ```bash
   mysql -h 127.0.0.1 -P 3306 -u course_app -p -D course_system -e "SELECT * FROM courses ORDER BY course_id;"
   ```

## 重复执行注意事项

`init.sql` 使用 `CREATE TABLE IF NOT EXISTS` 与 `REPLACE INTO`，可重复执行；它只覆盖统一实验数据，
不会删除其他表或数据。测试时若临时修改了 `courses.remaining`，结束后请重新执行脚本恢复统一数据。

## 连接配置

Tomcat 启动进程需提供以下环境变量（修改后重启 Tomcat）：

| 环境变量 | 示例值 | 说明 |
|---|---|---|
| `COURSE_DB_URL` | `jdbc:mysql://127.0.0.1:3306/course_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai` | JDBC 连接地址 |
| `COURSE_DB_USER` | `course_app` | 实验数据库账号 |
| `COURSE_DB_PASSWORD` | `<your-password>` | 实验数据库密码（不要提交到仓库） |

Windows PowerShell 示例（仅当前会话）：

```powershell
$env:COURSE_DB_URL = "jdbc:mysql://127.0.0.1:3306/course_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:COURSE_DB_USER = "course_app"
$env:COURSE_DB_PASSWORD = "<your-password>"
& "C:\apache-tomcat-10.1.62\bin\startup.bat"
```

Linux/macOS 示例：

```bash
export COURSE_DB_URL='jdbc:mysql://127.0.0.1:3306/course_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
export COURSE_DB_USER='course_app'
export COURSE_DB_PASSWORD='<your-password>'
$CATALINA_HOME/bin/startup.sh
```

DAO 在每次查询时读取这些变量，连接失败会向上抛出运行时异常，由 Controller 返回 HTTP 500，
不会伪装成登录失败或空课程列表。不要提交真实密码或含凭证的连接串。
