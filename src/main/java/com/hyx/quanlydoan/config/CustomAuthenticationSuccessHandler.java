package com.hyx.quanlydoan.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();
            if (role.equals("ROLE_ADMIN") || role.equals("ADMIN")) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            } else if (role.equals("ROLE_GIANG_VIEN") || role.equals("GIANG_VIEN")) {
                response.sendRedirect(request.getContextPath() + "/giang-vien/dashboard");
                return;
            } else if (role.equals("ROLE_SINH_VIEN") || role.equals("SINH_VIEN")) {
                response.sendRedirect(request.getContextPath() + "/sinh-vien/dashboard");
                return;
            }
        }

        response.sendRedirect(request.getContextPath() + "/");
    }
}
