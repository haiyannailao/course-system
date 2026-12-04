package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 数据访问层：自行编写 JDBC 连接、参数化查询与结果映射。
 * 连接配置只从进程环境变量读取，不在构造阶段初始化数据库。
 */
public class CourseDao {

    private static final String ENV_URL = "COURSE_DB_URL";
    private static final String ENV_USER = "COURSE_DB_USER";
    private static final String ENV_PASSWORD = "COURSE_DB_PASSWORD";

    private final String url;
    private final String user;
    private final String password;

    public CourseDao() {
        this.url = readRequired(ENV_URL);
        this.user = readOptional(ENV_USER);
        this.password = readOptional(ENV_PASSWORD);
    }

    private static String readRequired(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("缺少数据库环境变量: " + name);
        }
        return value;
    }

    /** 数据库不需要单独用户名/密码时允许省略，按契约传空字符串。 */
    private static String readOptional(String name) {
        String value = System.getenv(name);
        return (value == null) ? "" : value;
    }

    private Connection openConnection() {
        try {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ignored) {
                // JDBC 4 自动注册可用时忽略
            }
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new IllegalStateException("无法连接实验数据库（请检查服务状态与连接配置）", e);
        }
    }

    /** 按完整学号精确匹配（区分大小写、不忽略尾随空格）；不验证密码。 */
    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return null;
        }
        String sql = "SELECT student_id, student_name, password FROM students "
                + "WHERE BINARY student_id = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("student_id");
                    if (!studentId.equals(id)) {
                        return null;
                    }
                    return new StudentAccount(id, rs.getString("student_name"),
                            rs.getString("password"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询学生账号失败（请检查数据库结构）", e);
        }
    }

    /** 返回全部课程（含满员课程），按 courseId 升序；无数据时返回空 List。 */
    public List<Course> findAllCourses() {
        String sql = "SELECT course_id, course_name, teacher_name, credits, capacity, remaining "
                + "FROM courses ORDER BY course_id ASC";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Course> result = new ArrayList<>();
            while (rs.next()) {
                result.add(new Course(
                        rs.getString("course_id"),
                        rs.getString("course_name"),
                        rs.getString("teacher_name"),
                        rs.getInt("credits"),
                        rs.getInt("capacity"),
                        rs.getInt("remaining")
                ));
            }
            return Collections.unmodifiableList(result);
        } catch (SQLException e) {
            throw new IllegalStateException("查询课程失败（请检查数据库结构）", e);
        }
    }
}
