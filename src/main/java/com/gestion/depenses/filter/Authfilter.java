package com.gestion.depenses.filter;



import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/dashboard/*", "/depenses/*", "/categories/*", "/profil/*"})
public class Authfilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        boolean connecte = session != null && session.getAttribute("utilisateur") != null;

        if (!connecte) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
        } else {
            chain.doFilter(request, response);
        }
    }
}
