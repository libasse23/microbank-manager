package com.microbank.controller;

import com.microbank.model.Client;
import com.microbank.model.ClientStatut;
import com.microbank.service.AccountService;
import com.microbank.service.ClientService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;

/**
 * Gère la liste, la création, la modification, la suppression et le détail des clients.
 * Bonus 1 : upload de la pièce d'identité (scan/photo) lors de la création/modification.
 */
@WebServlet(name = "ClientServlet", urlPatterns = {"/clients", "/clients/*"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024) // 5 Mo max
public class ClientServlet extends HttpServlet {

    private final ClientService clientService = new ClientService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo(); // null, /create, /update, /delete, /details

        if (path == null || path.equals("/")) {
            listClients(req, resp);
        } else if (path.equals("/create")) {
            req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
        } else if (path.equals("/update")) {
            Long id = Long.valueOf(req.getParameter("id"));
            Client client = clientService.findById(id);
            if (client == null) {
                resp.sendRedirect(req.getContextPath() + "/clients");
                return;
            }
            req.setAttribute("client", client);
            req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
        } else if (path.equals("/delete")) {
            Long id = Long.valueOf(req.getParameter("id"));
            clientService.delete(id);
            resp.sendRedirect(req.getContextPath() + "/clients?success="
                    + URLEncoder.encode("Client supprimé.", "UTF-8"));
        } else if (path.equals("/details")) {
            Long id = Long.valueOf(req.getParameter("id"));
            Client client = clientService.findById(id);
            if (client == null) {
                resp.sendRedirect(req.getContextPath() + "/clients");
                return;
            }
            req.setAttribute("client", client);
            req.setAttribute("comptes", accountService.findByClient(id));
            if (req.getParameter("success") != null) {
                req.setAttribute("success", req.getParameter("success"));
            }
            req.getRequestDispatcher("/WEB-INF/views/clients/details.jsp").forward(req, resp);
        } else {
            listClients(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();

        if ("/create".equals(path)) {
            Client client = buildClientFromRequest(req, new Client());
            handleFileUpload(req, client);
            String error = clientService.save(client);
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("client", client);
                req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/clients/details?id=" + client.getId()
                    + "&success=" + URLEncoder.encode("Client créé avec succès.", "UTF-8"));
        } else if ("/update".equals(path)) {
            Long id = Long.valueOf(req.getParameter("id"));
            Client existing = clientService.findById(id);
            if (existing == null) {
                resp.sendRedirect(req.getContextPath() + "/clients");
                return;
            }
            Client client = buildClientFromRequest(req, existing);
            handleFileUpload(req, client);
            String error = clientService.save(client);
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("client", client);
                req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/clients/details?id=" + id
                    + "&success=" + URLEncoder.encode("Client modifié avec succès.", "UTF-8"));
        } else {
            resp.sendRedirect(req.getContextPath() + "/clients");
        }
    }

    /**
     * Bonus 1 : enregistre la pièce d'identité uploadée (si présente) dans
     * /uploads et mémorise son chemin relatif sur le client.
     */
    private void handleFileUpload(HttpServletRequest req, Client client) throws IOException, ServletException {
        Part filePart = req.getPart("pieceDocument");
        if (filePart == null || filePart.getSize() == 0) {
            return; // aucun fichier envoyé, on garde le document existant s'il y en a un
        }

        String submittedName = filePart.getSubmittedFileName();
        if (submittedName == null || submittedName.isBlank()) {
            return;
        }

        String ext = submittedName.contains(".")
                ? submittedName.substring(submittedName.lastIndexOf('.')) : "";
        String fileName = "client_" + System.currentTimeMillis() + ext;

        String uploadDir = getServletContext().getRealPath("/uploads");
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (InputStream is = filePart.getInputStream()) {
            Files.copy(is, new File(dir, fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        client.setPieceDocumentPath("uploads/" + fileName);
    }

    private void listClients(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String search = req.getParameter("search");
        int page = parseIntOrDefault(req.getParameter("page"), 0);
        int size = parseIntOrDefault(req.getParameter("size"), 10);

        List<Client> clients = clientService.search(search, page, size);
        long total = clientService.countSearch(search);
        int totalPages = (int) Math.ceil((double) total / size);

        req.setAttribute("clients", clients);
        req.setAttribute("search", search);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("total", total);
        if (req.getParameter("success") != null) {
            req.setAttribute("success", req.getParameter("success"));
        }

        req.getRequestDispatcher("/WEB-INF/views/clients/list.jsp").forward(req, resp);
    }

    private Client buildClientFromRequest(HttpServletRequest req, Client client) {
        client.setNom(req.getParameter("nom"));
        client.setPrenom(req.getParameter("prenom"));
        client.setTelephone(req.getParameter("telephone"));
        client.setEmail(req.getParameter("email"));
        client.setAdresse(req.getParameter("adresse"));
        client.setNumeroPiece(req.getParameter("numeroPiece"));

        String dob = req.getParameter("dateNaissance");
        if (dob != null && !dob.isBlank()) {
            client.setDateNaissance(LocalDate.parse(dob));
        }

        if (client.getDateCreation() == null) {
            client.setDateCreation(LocalDate.now());
        }
        if (client.getStatut() == null) {
            client.setStatut(ClientStatut.ACTIF);
        }
        return client;
    }

    private int parseIntOrDefault(String value, int def) {
        try {
            return value == null ? def : Math.max(0, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
