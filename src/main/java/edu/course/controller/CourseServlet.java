package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(CourseServlet.class.getName());

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession(false);
            Object attr = (session == null) ? null : session.getAttribute("studentId");
            if (!(attr instanceof String studentId) || studentId.isBlank()) {
                Json.write(resp, 401, "UNAUTHORIZED", "请先登录", "null");
                return;
            }

            List<Course> courses = service.getAvailableCourses();
            StringBuilder data = new StringBuilder("[");
            for (int i = 0; i < courses.size(); i++) {
                Course c = courses.get(i);
                if (i > 0) {
                    data.append(',');
                }
                data.append("{\"courseId\":").append(Json.q(c.courseId()))
                        .append(",\"courseName\":").append(Json.q(c.courseName()))
                        .append(",\"teacherName\":").append(Json.q(c.teacherName()))
                        .append(",\"credits\":").append(c.credits())
                        .append(",\"capacity\":").append(c.capacity())
                        .append(",\"remaining\":").append(c.remaining())
                        .append('}');
            }
            data.append(']');

            Json.write(resp, 200, "SUCCESS", "查询成功", data.toString());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "课程查询发生内部异常", e);
            Json.write(resp, 500, "INTERNAL_ERROR", "服务器内部错误", "null");
        }
    }
}
