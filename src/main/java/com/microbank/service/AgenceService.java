package com.microbank.service;

import com.microbank.dao.AgenceDAO;
import com.microbank.model.Agence;

import java.util.List;

public class AgenceService {

    private final AgenceDAO agenceDAO = new AgenceDAO();

    public List<Agence> findAll() {
        return agenceDAO.findAll();
    }

    public Agence findById(Long id) {
        return agenceDAO.findById(id);
    }

    public long countComptes(Long agenceId) {
        return agenceDAO.countComptes(agenceId);
    }

    public String save(Agence agence) {
        if (agence.getNom() == null || agence.getNom().trim().isEmpty()) {
            return "Le nom de l'agence est obligatoire.";
        }
        agenceDAO.save(agence);
        return null;
    }
}
