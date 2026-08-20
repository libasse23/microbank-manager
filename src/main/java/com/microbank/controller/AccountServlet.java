package com.microbank.controller;

import com.microbank.model.Account;
import com.microbank.model.Agence;
import com.microbank.model.Client;
import com.microbank.service.AccountService;
import com.microbank.service.AgenceService;
import com.microbank.service.ClientService;
import com.microbank.service.OperationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(name = "AccountServlet", urlPatterns = {"/accounts", "/accounts/*"})
public class AccountServlet extends HttpServlet {

    private final AccountService accountService = new AccountService();
    private final ClientService clientService = new ClientService();
    private final OperationService operationService = new OperationService();
    private final AgenceService agenceService = new AgenceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            listAccounts(req, resp);
        } else if (path.equals("/create")) {
            String clientId = req.getParameter("clientId");
            if (clientId != null) {
                req.setAttribute("client", clientService.findById(Long.valueOf(clientId)));
            }
            req.setAttribute("agences", agenceService.findAll());
            req.getRequestDispatcher("/WEB-INF/views/accounts/form.jsp").forward(req, resp);
        } else if (path.equals("/details")) {
            Long id = Long.valueOf(req.getParameter("id"));
            Account account = accountService.findById(id);
            if (account == null) {
                resp.sendRedirect(req.getContextPath() + "/accounts");
                return;
            }
            req.setAttribute("account", account);
            req.setAttribute("operations", operationService.findByAccount(id, 0, 5));
            if (req.getParameter("success") != null) {
                req.setAttribute("success", req.getParameter("success"));
            }
            req.getRequestDispatcher("/WEB-INF/views/accounts/details.jsp").forward(req, resp);
        } else {
            listAccounts(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if ("/create".equals(path)) {
            Long clientId = Long.valueOf(req.getParameter("clientId"));
            Client client = clientService.findById(clientId);
            String type = req.getParameter("type");
            BigDecimal depot;
            try {
                depot = new BigDecimal(req.getParameter("depotInitial"));
            } catch (Exception e) {
                depot = null;
            }

            Agence agence = null;
            String agenceId = req.getParameter("agenceId");
            if (agenceId != null && !agenceId.isBlank()) {
                agence = agenceService.findById(Long.valueOf(agenceId));
            }

            String error = accountService.openAccount(client, type, depot, agence);
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("client", client);
                req.setAttribute("agences", agenceService.findAll());
                req.getRequestDispatcher("/WEB-INF/views/accounts/form.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/clients/details?id=" + clientId
                    + "&success=" + java.net.URLEncoder.encode("Compte ouvert avec succès.", "UTF-8"));
        } else {
            resp.sendRedirect(req.getContextPath() + "/accounts");
        }
    }

    private void listAccounts(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String search = req.getParameter("search");
        int page = parseIntOrDefault(req.getParameter("page"), 0);
        int size = parseIntOrDefault(req.getParameter("size"), 10);

        List<Account> accounts = accountService.search(search, page, size);
        long total = accountService.countSearch(search);
        int totalPages = (int) Math.ceil((double) total / size);

        req.setAttribute("accounts", accounts);
        req.setAttribute("search", search);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("total", total);

        req.getRequestDispatcher("/WEB-INF/views/accounts/list.jsp").forward(req, resp);
    }

    private int parseIntOrDefault(String value, int def) {
        try {
            return value == null ? def : Math.max(0, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
