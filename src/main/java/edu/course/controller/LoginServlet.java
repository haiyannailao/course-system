package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Student;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final int SESSION_SECONDS = 1800;

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");

        try {
            if (!validRequest(req)) {
                invalidateSession(req);
                Json.write(resp, 400, "INVALID_PARAMETER", "学号和密码参数无效", "null");
                return;
            }

            String studentId = req.getParameter("studentId");
            String password = req.getParameter("password");
            Student student = service.login(studentId, password);
            if (student == null) {
                invalidateSession(req);
                Json.write(resp, 401, "INVALID_CREDENTIALS", "学号或密码错误", "null");
                return;
            }

            invalidateSession(req);
            HttpSession session = req.getSession(true);
            session.setAttribute("studentId", student.studentId());
            session.setMaxInactiveInterval(SESSION_SECONDS);

            String data = "{\"studentId\":" + Json.q(student.studentId())
                    + ",\"studentName\":" + Json.q(student.studentName()) + "}";
            Json.write(resp, 200, "SUCCESS", "登录成功", data);
        } catch (RuntimeException e) {
            invalidateSession(req);
            LOG.log(Level.SEVERE, "登录处理发生内部异常", e);
            Json.write(resp, 500, "INTERNAL_ERROR", "服务器内部错误", "null");
        }
    }

    private static boolean validRequest(HttpServletRequest req) {
        String contentType = req.getContentType();
        if (contentType == null
                || !contentType.toLowerCase(java.util.Locale.ROOT)
                        .startsWith("application/x-www-form-urlencoded")) {
            return false;
        }
        if (req.getQueryString() != null && !req.getQueryString().isEmpty()) {
            return false;
        }
        Map<String, String[]> params = req.getParameterMap();
        String[] ids = params.get("studentId");
        String[] passwords = params.get("password");
        if (ids == null || passwords == null || ids.length != 1 || passwords.length != 1) {
            return false;
        }
        for (String[] values : params.values()) {
            if (values.length != 1) {
                return false;
            }
        }
        return !ids[0].isBlank() && !passwords[0].isBlank();
    }

    private static void invalidateSession(HttpServletRequest req) {
        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();
        }
    }
}
