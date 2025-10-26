package org.example.bookretail.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        String email = authentication.getName();
        if (email.contains("staff.com")) {
            response.sendRedirect("/dashboard/staff");
            return;
        }
        if (email.contains("admin.com")) {
            response.sendRedirect("/dashboard/admin");
            return;
        }
        response.sendRedirect("/dashboard/user");
    }
}





