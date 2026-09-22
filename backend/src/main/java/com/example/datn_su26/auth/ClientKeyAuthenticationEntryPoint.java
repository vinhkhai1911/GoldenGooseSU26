package com.example.datn_su26.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

public class ClientKeyAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final String loginPath;

    public ClientKeyAuthenticationEntryPoint(String loginPath) {
        this.loginPath = loginPath;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException, ServletException {
        response.sendRedirect(request.getContextPath() + ShoppingClientContext.appendClientKey(request, loginPath));
    }
}
