package edu.course.controller;

/** Controller 层内的固定结构 JSON 序列化辅助，不引入第三方 JSON 库。 */
final class Json {

    private Json() {}

    /** 对字符串做合法 JSON 转义（双引号、反斜杠、控制字符）。 */
    static String q(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(value.length() + 8);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"'  -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    static void write(jakarta.servlet.http.HttpServletResponse resp,
                      int status, String code, String message, String dataJson)
            throws java.io.IOException {
        resp.setStatus(status);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        String body = "{\"code\":" + q(code)
                + ",\"message\":" + q(message)
                + ",\"data\":" + dataJson + "}";
        resp.getWriter().write(body);
    }
}
