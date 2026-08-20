package com.microbank.filter;

import com.microbank.model.Role;
import com.microbank.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Protège toutes les pages nécessitant une authentification.
 * Si l'utilisateur n'est pas connecté (pas de "user" en session),
 * il est redirigé vers /login.jsp.
 * Les pages réservées à l'ADMIN (/users/*) sont en plus contrôlées par rôle.
 */
@WebFilter(urlPatterns = {
        "/dashboard", "/clients/*", "/accounts/*", "/operations/*", "/users/*", "/agences/*"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // Gestion des utilisateurs et des agences réservée à l'ADMIN
        if ((req.getRequestURI().contains("/users") || req.getRequestURI().contains("/agences"))
                && user.getRole() != Role.ADMIN) {
            req.setAttribute("errorMessage", "Accès réservé à l'administrateur.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, res);
            return;
        }

        chain.doFilter(request, response);
    }
}
