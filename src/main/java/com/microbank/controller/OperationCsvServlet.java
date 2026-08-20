package com.microbank.controller;

import com.microbank.model.Account;
import com.microbank.model.Operation;
import com.microbank.model.OperationType;
import com.microbank.service.AccountService;
import com.microbank.service.OperationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exporte l'historique des opérations d'un compte au format CSV,
 * en conservant les filtres appliqués à l'écran (type, période, montants).
 */
@WebServlet(name = "OperationCsvServlet", urlPatterns = {"/operations/export-csv"})
public class OperationCsvServlet extends HttpServlet {

    private final OperationService operationService = new OperationService();
    private final AccountService accountService = new AccountService();
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long accountId = Long.valueOf(req.getParameter("accountId"));
        Account account = accountService.findById(accountId);
        if (account == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte introuvable");
            return;
        }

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

        // Pas de pagination pour l'export : on récupère toutes les lignes filtrées
        long total = operationService.countFilter(accountId, type, from, to, min, max);
        List<Operation> operations = operationService.filter(
                accountId, type, from, to, min, max, 0, (int) Math.max(total, 1));

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=operations_" + account.getNumeroCompte() + ".csv");

        PrintWriter writer = resp.getWriter();
        writer.write('\uFEFF'); // BOM pour Excel
        writer.println("Date;Reference;Type;Montant;Description");

        for (Operation op : operations) {
            writer.println(String.join(";",
                    op.getDateOperation().format(DF),
                    op.getReference(),
                    op.getType().toString(),
                    op.getMontant().toString(),
                    escapeCsv(op.getDescription())
            ));
        }
        writer.flush();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace(";", ",").replace("\n", " ").replace("\r", "");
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
}
