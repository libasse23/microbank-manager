package com.microbank.controller;

import com.microbank.dao.UserDAO;
import com.microbank.model.Role;
import com.microbank.model.User;
import com.microbank.model.UserStatut;
import com.microbank.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Gestion des utilisateurs (réservée à l'ADMIN, contrôlé par AuthFilter).
 */
@WebServlet(name = "UserServlet", urlPatterns = {"/users", "/users/*"})
public class UserServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            req.setAttribute("users", userDAO.findAll());
            req.getRequestDispatcher("/WEB-INF/views/users/list.jsp").forward(req, resp);
        } else if (path.equals("/create")) {
            req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, resp);
        } else if (path.equals("/toggle")) {
            Long id = Long.valueOf(req.getParameter("id"));
            User u = userDAO.findById(id);
            if (u != null) {
                u.setStatut(u.getStatut() == UserStatut.ACTIF ? UserStatut.INACTIF : UserStatut.ACTIF);
                userDAO.save(u);
            }
            resp.sendRedirect(req.getContextPath() + "/users");
        } else {
            resp.sendRedirect(req.getContextPath() + "/users");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if ("/create".equals(path)) {
            String nom = req.getParameter("nom");
            String prenom = req.getParameter("prenom");
            String login = req.getParameter("login");
            String password = req.getParameter("password");
            String role = req.getParameter("role");

            if (nom == null || nom.isBlank() || login == null || login.isBlank()
                    || password == null || password.isBlank()) {
                req.setAttribute("error", "Tous les champs obligatoires doivent être renseignés.");
                req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, resp);
                return;
            }
            if (userDAO.loginExists(login.trim())) {
                req.setAttribute("error", "Cet identifiant existe déjà.");
                req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, resp);
                return;
            }

            User user = new User(nom, prenom, login.trim(), PasswordUtil.hash(password), Role.valueOf(role));
            userDAO.save(user);
            resp.sendRedirect(req.getContextPath() + "/users");
        } else {
            resp.sendRedirect(req.getContextPath() + "/users");
        }
    }
}
