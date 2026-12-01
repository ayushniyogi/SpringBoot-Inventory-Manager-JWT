package com.ayush.myApp.security;

import com.ayush.myApp.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class SecurityErrorResponder {

    public void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
                      String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiError error = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message,
                request.getRequestURI(), null);
        response.getWriter().write(toJson(error));
    }

    private String toJson(ApiError error) {
        return "{\"timestamp\":\"" + error.timestamp() + "\",\"status\":" + error.status()
                + ",\"error\":\"" + escape(error.error()) + "\",\"message\":\""
                + escape(error.message()) + "\",\"path\":\"" + escape(error.path()) + "\"}";
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
