package com.microbank.controller;

import com.microbank.model.Agence;
import com.microbank.service.AgenceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Bonus 4 - Gestion des agences (réservée à l'ADMIN, contrôlé par AuthFilter).
 */
@WebServlet(name = "AgenceServlet", urlPatterns = {"/agences", "/agences/*"})
public class AgenceServlet extends HttpServlet {

    private final AgenceService agenceService = new AgenceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            java.util.List<Agence> agences = agenceService.findAll();
            java.util.Map<Long, Long> comptesParAgence = new java.util.HashMap<>();
            for (Agence a : agences) {
                comptesParAgence.put(a.getId(), agenceService.countComptes(a.getId()));
            }
            req.setAttribute("agences", agences);
            req.setAttribute("comptesParAgence", comptesParAgence);
            req.getRequestDispatcher("/WEB-INF/views/agences/list.jsp").forward(req, resp);
        } else if (path.equals("/create")) {
            req.getRequestDispatcher("/WEB-INF/views/agences/form.jsp").forward(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/agences");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if ("/create".equals(path)) {
            Agence agence = new Agence();
            agence.setNom(req.getParameter("nom"));
            agence.setAdresse(req.getParameter("adresse"));
            agence.setTelephone(req.getParameter("telephone"));

            String error = agenceService.save(agence);
            if (error != null) {
                req.setAttribute("error", error);
                req.getRequestDispatcher("/WEB-INF/views/agences/form.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/agences");
        } else {
            resp.sendRedirect(req.getContextPath() + "/agences");
        }
    }
}
