package com.lms.identity.infrastructure.security;

import com.lms.common.web.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.MDC;

/** Menulis respons galat berformat ProblemDetail dari filter keamanan. */
final class ProblemJsonWriter {

    private ProblemJsonWriter() {
    }

    static void write(HttpServletResponse response, int status, String title, String code, String detail)
            throws IOException {
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        String body = "{\"type\":\"about:blank\""
                + ",\"title\":\"" + escape(title) + "\""
                + ",\"status\":" + status
                + ",\"detail\":\"" + escape(detail) + "\""
                + ",\"code\":\"" + escape(code) + "\""
                + ",\"correlationId\":" + (correlationId == null ? "null" : "\"" + escape(correlationId) + "\"")
                + "}";
        response.setStatus(status);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(body);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}