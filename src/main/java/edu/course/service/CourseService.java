package edu.course.service;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.model.Student;
import edu.course.model.StudentAccount;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 业务逻辑层：验证学生身份、筛选可选课程。
 * 不引用 Servlet/HTTP/Session 对象，不维护会话。
 */
public class CourseService {

    private final CourseDao dao;

    public CourseService(CourseDao dao) {
        this.dao = Objects.requireNonNull(dao, "dao must not be null");
    }

    /** 登录成功返回不含密码的 Student；失败返回 null。 */
    public Student login(String studentId, String password) {
        if (studentId == null || studentId.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }
        StudentAccount account = dao.findStudentById(studentId);
        if (account == null) {
            return null;
        }
        if (!account.studentId().equals(studentId) || !account.password().equals(password)) {
            return null;
        }
        return new Student(account.studentId(), account.studentName());
    }

    /** 仅保留 remaining > 0 的课程，保持 DAO 返回的 courseId 升序。 */
    public List<Course> getAvailableCourses() {
        List<Course> all = dao.findAllCourses();
        List<Course> available = new ArrayList<>();
        for (Course course : all) {
            if (course.remaining() > 0) {
                available.add(course);
            }
        }
        return available;
    }
}
