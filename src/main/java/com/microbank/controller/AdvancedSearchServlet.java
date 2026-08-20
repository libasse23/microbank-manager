package com.microbank.controller;

import com.microbank.model.Operation;
import com.microbank.model.OperationType;
import com.microbank.service.OperationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Bonus 2 - Recherche avancée combinée sur toutes les opérations :
 * client (nom/prénom) + type + période + montant min/max, avec pagination JPA.
 */
@WebServlet(name = "AdvancedSearchServlet", urlPatterns = {"/operations/search"})
public class AdvancedSearchServlet extends HttpServlet {

    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String clientSearch = req.getParameter("client");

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

        int page = parseIntOrDefault(req.getParameter("page"), 0);
        int size = parseIntOrDefault(req.getParameter("size"), 10);

        boolean hasCriteria = (clientSearch != null && !clientSearch.isBlank()) || type != null
                || from != null || to != null || min != null || max != null;

        if (hasCriteria) {
            List<Operation> operations = operationService.advancedSearch(clientSearch, type, from, to, min, max, page, size);
            long total = operationService.countAdvancedSearch(clientSearch, type, from, to, min, max);
            int totalPages = (int) Math.ceil((double) total / size);

            req.setAttribute("operations", operations);
            req.setAttribute("total", total);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("page", page);
            req.setAttribute("size", size);
        }

        req.setAttribute("client", clientSearch);
        req.setAttribute("type", typeParam);
        req.setAttribute("du", req.getParameter("du"));
        req.setAttribute("au", req.getParameter("au"));
        req.setAttribute("montantMin", req.getParameter("montantMin"));
        req.setAttribute("montantMax", req.getParameter("montantMax"));

        req.getRequestDispatcher("/WEB-INF/views/operations/search.jsp").forward(req, resp);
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
