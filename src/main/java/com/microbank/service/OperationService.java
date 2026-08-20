package com.microbank.service;

import com.microbank.dao.OperationDAO;
import com.microbank.model.*;
import com.microbank.util.JPAUtil;
import com.microbank.util.ReferenceGenerator;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contient la logique métier des opérations bancaires.
 * Chaque opération financière (dépôt, retrait, virement) est exécutée
 * dans UNE SEULE transaction JPA : soit tout est validé, soit tout est
 * annulé (rollback) en cas d'erreur, conformément au cahier des charges.
 */
public class OperationService {

    private final OperationDAO operationDAO = new OperationDAO();

    // ---------- DÉPÔT ----------
    public String deposit(Long accountId, BigDecimal montant, User agent, String description) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            return "Le montant doit être supérieur à 0.";
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Account account = em.find(Account.class, accountId);
            if (account == null) {
                tx.rollback();
                return "Compte introuvable.";
            }
            if (account.getStatut() != CompteStatut.ACTIF) {
                tx.rollback();
                return "Le compte n'est pas actif.";
            }

            account.setSolde(account.getSolde().add(montant));
            em.merge(account);

            Operation op = new Operation();
            op.setReference(ReferenceGenerator.nextOperationReference());
            op.setType(OperationType.DEPOT);
            op.setMontant(montant);
            op.setDateOperation(LocalDateTime.now());
            op.setDescription(description == null || description.isBlank() ? "Dépôt" : description);
            op.setAccount(account);
            op.setUser(em.find(User.class, agent.getId()));
            em.persist(op);

            tx.commit();
            return null;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            return "Erreur lors du dépôt : " + e.getMessage();
        } finally {
            em.close();
        }
    }

    // ---------- RETRAIT ----------
    public String withdraw(Long accountId, BigDecimal montant, User agent, String description) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            return "Le montant doit être supérieur à 0.";
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Account account = em.find(Account.class, accountId);
            if (account == null) {
                tx.rollback();
                return "Compte introuvable.";
            }
            if (account.getStatut() != CompteStatut.ACTIF) {
                tx.rollback();
                return "Le compte n'est pas actif.";
            }
            if (account.getSolde().compareTo(montant) < 0) {
                tx.rollback();
                return "Solde insuffisant.";
            }

            account.setSolde(account.getSolde().subtract(montant));
            em.merge(account);

            Operation op = new Operation();
            op.setReference(ReferenceGenerator.nextOperationReference());
            op.setType(OperationType.RETRAIT);
            op.setMontant(montant);
            op.setDateOperation(LocalDateTime.now());
            op.setDescription(description == null || description.isBlank() ? "Retrait" : description);
            op.setAccount(account);
            op.setUser(em.find(User.class, agent.getId()));
            em.persist(op);

            tx.commit();
            return null;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            return "Erreur lors du retrait : " + e.getMessage();
        } finally {
            em.close();
        }
    }

    // ---------- VIREMENT ----------
    /**
     * Débit du compte source + crédit du compte destination + deux écritures
     * d'opération, le tout dans une seule et même transaction JPA.
     * En cas d'erreur à n'importe quelle étape : ROLLBACK complet.
     */
    public String transfer(Long sourceId, Long destId, BigDecimal montant, User agent, String description) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            return "Le montant doit être supérieur à 0.";
        }
        if (sourceId.equals(destId)) {
            return "Les comptes source et destination doivent être différents.";
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Account source = em.find(Account.class, sourceId);
            Account dest = em.find(Account.class, destId);

            if (source == null || dest == null) {
                tx.rollback();
                return "Compte source ou destination introuvable.";
            }
            if (source.getStatut() != CompteStatut.ACTIF || dest.getStatut() != CompteStatut.ACTIF) {
                tx.rollback();
                return "Les deux comptes doivent être actifs.";
            }
            if (source.getSolde().compareTo(montant) < 0) {
                tx.rollback();
                return "Solde insuffisant sur le compte source.";
            }

            // Débit du compte source
            source.setSolde(source.getSolde().subtract(montant));
            em.merge(source);

            // Crédit du compte destination
            dest.setSolde(dest.getSolde().add(montant));
            em.merge(dest);

            User u = em.find(User.class, agent.getId());
            String desc = description == null || description.isBlank()
                    ? "Virement vers " + dest.getNumeroCompte() : description;

            Operation debit = new Operation();
            debit.setReference(ReferenceGenerator.nextOperationReference());
            debit.setType(OperationType.VIREMENT_DEBIT);
            debit.setMontant(montant);
            debit.setDateOperation(LocalDateTime.now());
            debit.setDescription("Virement émis vers " + dest.getNumeroCompte()
                    + (description != null && !description.isBlank() ? " - " + description : ""));
            debit.setAccount(source);
            debit.setUser(u);
            em.persist(debit);

            Operation credit = new Operation();
            credit.setReference(ReferenceGenerator.nextOperationReference());
            credit.setType(OperationType.VIREMENT_CREDIT);
            credit.setMontant(montant);
            credit.setDateOperation(LocalDateTime.now());
            credit.setDescription("Virement reçu de " + source.getNumeroCompte()
                    + (description != null && !description.isBlank() ? " - " + description : ""));
            credit.setAccount(dest);
            credit.setUser(u);
            em.persist(credit);

            tx.commit();
            return null;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            return "Erreur lors du virement : " + e.getMessage();
        } finally {
            em.close();
        }
    }

    // ---------- Consultation ----------
    public List<Operation> findByAccount(Long accountId, int page, int size) {
        return operationDAO.findByAccount(accountId, page, size);
    }

    public long countByAccount(Long accountId) {
        return operationDAO.countByAccount(accountId);
    }

    public List<Operation> filter(Long accountId, OperationType type, LocalDateTime from, LocalDateTime to,
                                   BigDecimal min, BigDecimal max, int page, int size) {
        return operationDAO.filter(accountId, type, from, to, min, max, page, size);
    }

    public long countFilter(Long accountId, OperationType type, LocalDateTime from, LocalDateTime to,
                             BigDecimal min, BigDecimal max) {
        return operationDAO.countFilter(accountId, type, from, to, min, max);
    }

    public List<Operation> findAllByAccount(Long accountId) {
        return operationDAO.findAllByAccount(accountId);
    }

    public long countToday() {
        return operationDAO.countToday();
    }

    // ---------- Bonus 2 : recherche avancée combinée ----------
    public List<Operation> advancedSearch(String clientSearch, OperationType type, LocalDateTime from, LocalDateTime to,
                                           BigDecimal min, BigDecimal max, int page, int size) {
        return operationDAO.advancedSearch(clientSearch, type, from, to, min, max, page, size);
    }

    public long countAdvancedSearch(String clientSearch, OperationType type, LocalDateTime from, LocalDateTime to,
                                     BigDecimal min, BigDecimal max) {
        return operationDAO.countAdvancedSearch(clientSearch, type, from, to, min, max);
    }
}
