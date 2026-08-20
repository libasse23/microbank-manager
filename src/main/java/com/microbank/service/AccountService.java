package com.microbank.service;

import com.microbank.dao.AccountDAO;
import com.microbank.model.Account;
import com.microbank.model.Client;
import com.microbank.model.CompteStatut;
import com.microbank.util.ReferenceGenerator;

import java.math.BigDecimal;
import java.util.List;

public class AccountService {

    private final AccountDAO accountDAO = new AccountDAO();

    public List<Account> search(String search, int page, int size) {
        return accountDAO.search(search, page, size);
    }

    public long countSearch(String search) {
        return accountDAO.countSearch(search);
    }

    public long countAll() {
        return accountDAO.countAll();
    }

    public BigDecimal totalSoldes() {
        return accountDAO.sumSoldes();
    }

    // ---------- Bonus 3 : dashboard amélioré ----------
    public long countByStatut(CompteStatut statut) {
        return accountDAO.countByStatut(statut);
    }

    public List<Object[]> countByType() {
        return accountDAO.countByType();
    }

    public List<Object[]> top5ClientsBySolde() {
        return accountDAO.top5ClientsBySolde();
    }

    public Account findById(Long id) {
        return accountDAO.findById(id);
    }

    public List<Account> findByClient(Long clientId) {
        return accountDAO.findByClient(clientId);
    }

    /**
     * Ouvre un nouveau compte pour un client avec un dépôt initial.
     * L'agence est optionnelle (bonus 4 - gestion des agences).
     * Retourne un message d'erreur ou null si l'ouverture a réussi.
     */
    public String openAccount(Client client, String type, BigDecimal depotInitial, com.microbank.model.Agence agence) {
        if (client == null) {
            return "Client introuvable.";
        }
        if (depotInitial == null || depotInitial.compareTo(BigDecimal.ZERO) < 0) {
            return "Le dépôt initial doit être positif ou nul.";
        }

        Account account = new Account();
        String numero;
        do {
            numero = ReferenceGenerator.nextAccountNumber();
        } while (accountDAO.numeroExists(numero));

        account.setNumeroCompte(numero);
        try {
            account.setType(com.microbank.model.CompteType.valueOf(type));
        } catch (Exception e) {
            return "Type de compte invalide.";
        }
        account.setSolde(depotInitial);
        account.setStatut(CompteStatut.ACTIF);
        account.setClient(client);
        account.setAgence(agence);

        accountDAO.save(account);
        return null;
    }

    public void updateStatut(Long accountId, CompteStatut statut) {
        Account a = accountDAO.findById(accountId);
        if (a != null) {
            a.setStatut(statut);
            accountDAO.save(a);
        }
    }
}
