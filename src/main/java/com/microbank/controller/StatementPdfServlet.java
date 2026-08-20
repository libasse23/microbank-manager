package com.microbank.controller;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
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
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Génère le relevé de compte au format PDF (bibliothèque OpenPDF).
 * Accepte en option une période (paramètres "du" et "au") pour ne
 * lister que les opérations de cette période.
 */
@WebServlet(name = "StatementPdfServlet", urlPatterns = {"/operations/statement-pdf"})
public class StatementPdfServlet extends HttpServlet {

    private final AccountService accountService = new AccountService();
    private final OperationService operationService = new OperationService();
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long accountId = Long.valueOf(req.getParameter("accountId"));
        Account account = accountService.findById(accountId);
        if (account == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte introuvable");
            return;
        }

        String duParam = req.getParameter("du");
        String auParam = req.getParameter("au");
        LocalDateTime du = parseDate(duParam, true);
        LocalDateTime au = parseDate(auParam, false);

        List<Operation> operations;
        if (du != null || au != null) {
            long total = operationService.countFilter(accountId, null, du, au, null, null);
            operations = operationService.filter(accountId, null, du, au, null, null, 0, (int) Math.max(total, 1));
        } else {
            operations = operationService.findAllByAccount(accountId);
        }

        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition",
                "attachment; filename=releve_" + account.getNumeroCompte() + ".pdf");

        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        try {
            OutputStream out = resp.getOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            Paragraph title = new Paragraph("MICROBANK", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("RELEVÉ DE COMPTE", boldFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(15);
            document.add(subtitle);

            document.add(new Paragraph("Client : " + account.getClient().getNomComplet(), normalFont));
            document.add(new Paragraph("Compte : " + account.getNumeroCompte(), normalFont));
            document.add(new Paragraph("Type : " + account.getType(), normalFont));
            document.add(new Paragraph("Date d'ouverture : " + account.getDateOuverture().format(DF), normalFont));

            String periode = "Période : "
                    + (du != null ? du.toLocalDate().format(DF) : "début")
                    + " au "
                    + (au != null ? au.toLocalDate().format(DF) : "aujourd'hui");
            document.add(new Paragraph(periode, boldFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2, 2, 3, 3});

            addHeaderCell(table, "Date", boldFont);
            addHeaderCell(table, "Référence", boldFont);
            addHeaderCell(table, "Type", boldFont);
            addHeaderCell(table, "Montant (FCFA)", boldFont);

            BigDecimal totalDepots = BigDecimal.ZERO;
            BigDecimal totalRetraits = BigDecimal.ZERO;

            for (Operation op : operations) {
                table.addCell(new PdfPCell(new Phrase(op.getDateOperation().format(DF), normalFont)));
                table.addCell(new PdfPCell(new Phrase(op.getReference(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(op.getType().toString(), normalFont)));

                boolean credit = op.getType() == OperationType.DEPOT
                        || op.getType() == OperationType.VIREMENT_CREDIT;
                String sign = credit ? "+" : "-";
                table.addCell(new PdfPCell(new Phrase(sign + " " + op.getMontant(), normalFont)));

                if (credit) {
                    totalDepots = totalDepots.add(op.getMontant());
                } else {
                    totalRetraits = totalRetraits.add(op.getMontant());
                }
            }
            document.add(table);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Total des dépôts / crédits : " + totalDepots + " FCFA", normalFont));
            document.add(new Paragraph("Total des retraits / débits : " + totalRetraits + " FCFA", normalFont));

            Paragraph solde = new Paragraph("Solde final : " + account.getSolde() + " FCFA", boldFont);
            solde.setSpacingBefore(10);
            document.add(solde);

            document.close();
        } catch (DocumentException e) {
            throw new ServletException("Erreur génération PDF", e);
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new java.awt.Color(230, 230, 230));
        table.addCell(cell);
    }

    private LocalDateTime parseDate(String value, boolean startOfDay) {
        if (value == null || value.isBlank()) return null;
        LocalDate date = LocalDate.parse(value);
        return startOfDay ? date.atStartOfDay() : date.atTime(LocalTime.MAX);
    }
}
