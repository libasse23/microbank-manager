package com.microbank.service;

import com.microbank.dao.ClientDAO;
import com.microbank.model.Client;

import java.util.List;

public class ClientService {

    private final ClientDAO clientDAO = new ClientDAO();

    public List<Client> search(String search, int page, int size) {
        return clientDAO.search(search, page, size);
    }

    public long countSearch(String search) {
        return clientDAO.countSearch(search);
    }

    public long countAll() {
        return clientDAO.countAll();
    }

    public Client findById(Long id) {
        return clientDAO.findById(id);
    }

    /** Valide et enregistre un client. Retourne un message d'erreur ou null si OK. */
    public String save(Client client) {
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            return "Le nom est obligatoire.";
        }
        if (client.getPrenom() == null || client.getPrenom().trim().isEmpty()) {
            return "Le prénom est obligatoire.";
        }
        if (client.getTelephone() == null || client.getTelephone().trim().isEmpty()) {
            return "Le téléphone est obligatoire.";
        }
        if (client.getEmail() != null && !client.getEmail().isEmpty()
                && !client.getEmail().matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            return "L'adresse email n'est pas valide.";
        }
        clientDAO.save(client);
        return null;
    }

    public void delete(Long id) {
        clientDAO.delete(id);
    }
}
