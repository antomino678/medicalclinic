package com.antomino678.medicalclinic.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        ContentCachingRequestWrapper requestCopy = new ContentCachingRequestWrapper(request, 10_000);
        ContentCachingResponseWrapper responseCopy = new ContentCachingResponseWrapper(response);
        String url = request.getMethod() + " " + request.getRequestURI()
                + (request.getQueryString() != null ? "?" + request.getQueryString() : "");

        try {
            filterChain.doFilter(requestCopy, responseCopy);
        } finally {
            String requestBody = new String(requestCopy.getContentAsByteArray(), StandardCharsets.UTF_8)
                    .replaceAll("(\"(password|newPassword)\"\\s*:\\s*)\"[^\"]*\"", "$1\"***\"");
            String responseBody = new String(responseCopy.getContentAsByteArray(), StandardCharsets.UTF_8);
            log.info("Request: {} body: {}", url, requestBody);
            log.info("Response: {} status: {} body: {}", url, responseCopy.getStatus(), responseBody);
            responseCopy.copyBodyToResponse();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().contains("/swagger-ui") || request.getRequestURI().contains("/v3/api-docs");
    }
}
