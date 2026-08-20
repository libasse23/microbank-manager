package com.microbank.controller;

import com.microbank.model.CompteStatut;
import com.microbank.service.AccountService;
import com.microbank.service.ClientService;
import com.microbank.service.OperationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    private final ClientService clientService = new ClientService();
    private final AccountService accountService = new AccountService();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("nbClients", clientService.countAll());
        req.setAttribute("nbComptes", accountService.countAll());
        req.setAttribute("soldeTotal", accountService.totalSoldes());
        req.setAttribute("operationsDuJour", operationService.countToday());

        // Bonus 3 - Dashboard amélioré
        req.setAttribute("nbComptesActifs", accountService.countByStatut(CompteStatut.ACTIF));
        req.setAttribute("nbComptesBloques", accountService.countByStatut(CompteStatut.BLOQUE));
        req.setAttribute("nbComptesClotures", accountService.countByStatut(CompteStatut.CLOTURE));
        req.setAttribute("repartitionType", accountService.countByType());
        req.setAttribute("topClients", accountService.top5ClientsBySolde());

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
