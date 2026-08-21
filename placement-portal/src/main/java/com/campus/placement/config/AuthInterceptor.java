package com.campus.placement.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);

        if (uri.startsWith("/student")) {
            if (session == null || session.getAttribute("studentId") == null) {
                response.sendRedirect("/login/student");
                return false;
            }
        } else if (uri.startsWith("/officer")) {
            if (session == null || session.getAttribute("officerId") == null) {
                response.sendRedirect("/login/officer");
                return false;
            }
        }
        return true;
    }
}
