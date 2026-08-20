package com.microbank.controller;

import com.microbank.dao.UserDAO;
import com.microbank.model.User;
import com.microbank.model.UserStatut;
import com.microbank.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String login = req.getParameter("login");
        String password = req.getParameter("password");

        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Veuillez saisir votre identifiant et votre mot de passe.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        User user = userDAO.findByLogin(login.trim());

        if (user == null || !PasswordUtil.matches(password, user.getPassword())) {
            req.setAttribute("error", "Identifiant ou mot de passe incorrect.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        if (user.getStatut() == UserStatut.INACTIF) {
            req.setAttribute("error", "Votre compte est désactivé. Contactez un administrateur.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession();
        session.setAttribute("user", user);

        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
