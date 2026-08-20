package com.microbank.dao;

import com.microbank.model.Operation;
import com.microbank.model.OperationType;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO de lecture pour l'historique des opérations : recherche, filtres,
 * pagination JPA (setFirstResult / setMaxResults).
 * Les écritures transactionnelles (dépôt/retrait/virement) sont gérées
 * par OperationService car elles impliquent plusieurs entités dans la
 * même transaction.
 */
public class OperationDAO {

    public List<Operation> findByAccount(Long accountId, int page, int size) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Operation> q = em.createQuery(
                    "SELECT o FROM Operation o WHERE o.account.id = :aid ORDER BY o.dateOperation DESC",
                    Operation.class);
            q.setParameter("aid", accountId);
            q.setFirstResult(page * size);
            q.setMaxResults(size);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public long countByAccount(Long accountId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> q = em.createQuery(
                    "SELECT COUNT(o) FROM Operation o WHERE o.account.id = :aid", Long.class);
            q.setParameter("aid", accountId);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Filtre par type / période / montant min-max, avec pagination JPA.
     */
    public List<Operation> filter(Long accountId, OperationType type,
                                   LocalDateTime from, LocalDateTime to,
                                   BigDecimal montantMin, BigDecimal montantMax,
                                   int page, int size) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT o FROM Operation o WHERE o.account.id = :aid ");
            if (type != null) jpql.append("AND o.type = :type ");
            if (from != null) jpql.append("AND o.dateOperation >= :from ");
            if (to != null) jpql.append("AND o.dateOperation <= :to ");
            if (montantMin != null) jpql.append("AND o.montant >= :min ");
            if (montantMax != null) jpql.append("AND o.montant <= :max ");
            jpql.append("ORDER BY o.dateOperation DESC");

            TypedQuery<Operation> q = em.createQuery(jpql.toString(), Operation.class);
            q.setParameter("aid", accountId);
            if (type != null) q.setParameter("type", type);
            if (from != null) q.setParameter("from", from);
            if (to != null) q.setParameter("to", to);
            if (montantMin != null) q.setParameter("min", montantMin);
            if (montantMax != null) q.setParameter("max", montantMax);

            q.setFirstResult(page * size);
            q.setMaxResults(size);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public long countFilter(Long accountId, OperationType type,
                             LocalDateTime from, LocalDateTime to,
                             BigDecimal montantMin, BigDecimal montantMax) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(o) FROM Operation o WHERE o.account.id = :aid ");
            if (type != null) jpql.append("AND o.type = :type ");
            if (from != null) jpql.append("AND o.dateOperation >= :from ");
            if (to != null) jpql.append("AND o.dateOperation <= :to ");
            if (montantMin != null) jpql.append("AND o.montant >= :min ");
            if (montantMax != null) jpql.append("AND o.montant <= :max ");

            TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
            q.setParameter("aid", accountId);
            if (type != null) q.setParameter("type", type);
            if (from != null) q.setParameter("from", from);
            if (to != null) q.setParameter("to", to);
            if (montantMin != null) q.setParameter("min", montantMin);
            if (montantMax != null) q.setParameter("max", montantMax);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    /** Toutes les opérations d'un compte, non paginé (pour PDF / CSV). */
    public List<Operation> findAllByAccount(Long accountId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Operation> q = em.createQuery(
                    "SELECT o FROM Operation o WHERE o.account.id = :aid ORDER BY o.dateOperation ASC",
                    Operation.class);
            q.setParameter("aid", accountId);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public long countToday() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            java.time.LocalDateTime startOfDay = java.time.LocalDate.now().atStartOfDay();
            TypedQuery<Long> q = em.createQuery(
                    "SELECT COUNT(o) FROM Operation o WHERE o.dateOperation >= :start", Long.class);
            q.setParameter("start", startOfDay);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Bonus 2 - Recherche avancée combinée : nom/prénom client, type,
     * période, montant min/max, tous comptes confondus. Pagination JPA.
     */
    public List<Operation> advancedSearch(String clientSearch, OperationType type,
                                           LocalDateTime from, LocalDateTime to,
                                           BigDecimal montantMin, BigDecimal montantMax,
                                           int page, int size) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT o FROM Operation o JOIN o.account a JOIN a.client c WHERE 1=1 ");
            appendAdvancedFilters(jpql, clientSearch, type, from, to, montantMin, montantMax);
            jpql.append("ORDER BY o.dateOperation DESC");

            TypedQuery<Operation> q = em.createQuery(jpql.toString(), Operation.class);
            bindAdvancedParams(q, clientSearch, type, from, to, montantMin, montantMax);
            q.setFirstResult(page * size);
            q.setMaxResults(size);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public long countAdvancedSearch(String clientSearch, OperationType type,
                                     LocalDateTime from, LocalDateTime to,
                                     BigDecimal montantMin, BigDecimal montantMax) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(o) FROM Operation o JOIN o.account a JOIN a.client c WHERE 1=1 ");
            appendAdvancedFilters(jpql, clientSearch, type, from, to, montantMin, montantMax);

            TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
            bindAdvancedParams(q, clientSearch, type, from, to, montantMin, montantMax);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    private void appendAdvancedFilters(StringBuilder jpql, String clientSearch, OperationType type,
                                        LocalDateTime from, LocalDateTime to,
                                        BigDecimal montantMin, BigDecimal montantMax) {
        if (clientSearch != null && !clientSearch.isBlank()) {
            jpql.append("AND (LOWER(c.nom) LIKE :cs OR LOWER(c.prenom) LIKE :cs) ");
        }
        if (type != null) jpql.append("AND o.type = :type ");
        if (from != null) jpql.append("AND o.dateOperation >= :from ");
        if (to != null) jpql.append("AND o.dateOperation <= :to ");
        if (montantMin != null) jpql.append("AND o.montant >= :min ");
        if (montantMax != null) jpql.append("AND o.montant <= :max ");
    }

    private void bindAdvancedParams(jakarta.persistence.Query q, String clientSearch, OperationType type,
                                     LocalDateTime from, LocalDateTime to,
                                     BigDecimal montantMin, BigDecimal montantMax) {
        if (clientSearch != null && !clientSearch.isBlank()) {
            q.setParameter("cs", "%" + clientSearch.toLowerCase() + "%");
        }
        if (type != null) q.setParameter("type", type);
        if (from != null) q.setParameter("from", from);
        if (to != null) q.setParameter("to", to);
        if (montantMin != null) q.setParameter("min", montantMin);
        if (montantMax != null) q.setParameter("max", montantMax);
    }
}
