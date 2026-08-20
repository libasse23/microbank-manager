package com.microbank.controller;

import com.microbank.model.*;
import com.microbank.service.AccountService;
import com.microbank.service.OperationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@WebServlet(name = "OperationServlet", urlPatterns = {"/operations", "/operations/*"})
public class OperationServlet extends HttpServlet {

    private final OperationService operationService = new OperationService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            listOperations(req, resp);
        } else if (path.equals("/deposit")) {
            loadAccountIfPresent(req);
            req.getRequestDispatcher("/WEB-INF/views/operations/deposit.jsp").forward(req, resp);
        } else if (path.equals("/withdraw")) {
            loadAccountIfPresent(req);
            req.getRequestDispatcher("/WEB-INF/views/operations/withdraw.jsp").forward(req, resp);
        } else if (path.equals("/transfer")) {
            loadAccountIfPresent(req);
            req.getRequestDispatcher("/WEB-INF/views/operations/transfer.jsp").forward(req, resp);
        } else {
            listOperations(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        HttpSession session = req.getSession();
        User agent = (User) session.getAttribute("user");

        if ("/deposit".equals(path)) {
            Long accountId = Long.valueOf(req.getParameter("accountId"));
            BigDecimal montant = parseAmount(req.getParameter("montant"));
            String desc = req.getParameter("description");

            String error = operationService.deposit(accountId, montant, agent, desc);
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("account", accountService.findById(accountId));
                req.getRequestDispatcher("/WEB-INF/views/operations/deposit.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/accounts/details?id=" + accountId
                    + "&success=" + java.net.URLEncoder.encode("Dépôt de " + montant + " FCFA effectué avec succès.", "UTF-8"));

        } else if ("/withdraw".equals(path)) {
            Long accountId = Long.valueOf(req.getParameter("accountId"));
            BigDecimal montant = parseAmount(req.getParameter("montant"));
            String desc = req.getParameter("description");

            String error = operationService.withdraw(accountId, montant, agent, desc);
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("account", accountService.findById(accountId));
                req.getRequestDispatcher("/WEB-INF/views/operations/withdraw.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/accounts/details?id=" + accountId
                    + "&success=" + java.net.URLEncoder.encode("Retrait de " + montant + " FCFA effectué avec succès.", "UTF-8"));

        } else if ("/transfer".equals(path)) {
            Long sourceId = Long.valueOf(req.getParameter("sourceId"));
            String destNumero = req.getParameter("destNumero");
            BigDecimal montant = parseAmount(req.getParameter("montant"));
            String desc = req.getParameter("description");

            var destAccount = new com.microbank.dao.AccountDAO().findByNumero(destNumero);
            if (destAccount == null) {
                req.setAttribute("error", "Compte destinataire introuvable : " + destNumero);
                req.setAttribute("account", accountService.findById(sourceId));
                req.getRequestDispatcher("/WEB-INF/views/operations/transfer.jsp").forward(req, resp);
                return;
            }

            String error = operationService.transfer(sourceId, destAccount.getId(), montant, agent, desc);
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("account", accountService.findById(sourceId));
                req.getRequestDispatcher("/WEB-INF/views/operations/transfer.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/accounts/details?id=" + sourceId
                    + "&success=" + java.net.URLEncoder.encode("Virement de " + montant + " FCFA vers " + destNumero + " effectué avec succès.", "UTF-8"));

        } else {
            resp.sendRedirect(req.getContextPath() + "/operations");
        }
    }

    private void loadAccountIfPresent(HttpServletRequest req) {
        String accountId = req.getParameter("accountId");
        if (accountId != null && !accountId.isBlank()) {
            req.setAttribute("account", accountService.findById(Long.valueOf(accountId)));
        }
    }

    private void listOperations(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long accountId = req.getParameter("accountId") != null
                ? Long.valueOf(req.getParameter("accountId")) : null;

        if (accountId == null) {
            resp.sendRedirect(req.getContextPath() + "/accounts");
            return;
        }

        int page = parseIntOrDefault(req.getParameter("page"), 0);
        int size = parseIntOrDefault(req.getParameter("size"), 10);

        String typeParam = req.getParameter("type");
        OperationType type = null;
        if (typeParam != null && !typeParam.isBlank() && !typeParam.equals("TOUS")) {
            try {
                type = OperationType.valueOf(typeParam);
            } catch (IllegalArgumentException ignored) {}
        }

        LocalDateTime from = parseDate(req.getParameter("du"), true);
        LocalDateTime to = parseDate(req.getParameter("au"), false);

        BigDecimal min = parseAmount(req.getParameter("montantMin"));
        BigDecimal max = parseAmount(req.getParameter("montantMax"));

        List<Operation> operations = operationService.filter(accountId, type, from, to, min, max, page, size);
        long total = operationService.countFilter(accountId, type, from, to, min, max);
        int totalPages = (int) Math.ceil((double) total / size);

        req.setAttribute("account", accountService.findById(accountId));
        req.setAttribute("operations", operations);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("total", total);
        req.setAttribute("type", typeParam);
        req.setAttribute("du", req.getParameter("du"));
        req.setAttribute("au", req.getParameter("au"));
        req.setAttribute("montantMin", req.getParameter("montantMin"));
        req.setAttribute("montantMax", req.getParameter("montantMax"));

        req.getRequestDispatcher("/WEB-INF/views/operations/list.jsp").forward(req, resp);
    }

    private BigDecimal parseAmount(String value) {
        try {
            return (value == null || value.isBlank()) ? null : new BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDateTime parseDate(String value, boolean startOfDay) {
        if (value == null || value.isBlank()) return null;
        LocalDate date = LocalDate.parse(value);
        return startOfDay ? date.atStartOfDay() : date.atTime(LocalTime.MAX);
    }

    private int parseIntOrDefault(String value, int def) {
        try {
            return value == null ? def : Math.max(0, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
