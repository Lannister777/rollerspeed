package com.rollerspeed.config;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

public class CustomAuthSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String targetUrl = "/";
        for (GrantedAuthority auth : authentication.getAuthorities()) {
            String role = auth.getAuthority();
            if ("ROLE_ADMIN".equals(role)) {
                targetUrl = "/admin";
                break;
            } else if ("ROLE_INSTRUCTOR".equals(role)) {
                targetUrl = "/instructor";
            } else if ("ROLE_ALUMNO".equals(role)) {
                targetUrl = "/alumno";
            }
        }
        response.sendRedirect(targetUrl);
    }
}
