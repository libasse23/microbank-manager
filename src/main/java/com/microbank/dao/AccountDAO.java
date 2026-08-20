package com.microbank.dao;

import com.microbank.model.Account;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class AccountDAO {

    public Account findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Account.class, id);
        } finally {
            em.close();
        }
    }

    public Account findByNumero(String numeroCompte) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Account> q = em.createQuery(
                    "SELECT a FROM Account a WHERE a.numeroCompte = :num", Account.class);
            q.setParameter("num", numeroCompte);
            List<Account> result = q.getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    public boolean numeroExists(String numeroCompte) {
        return findByNumero(numeroCompte) != null;
    }

    public List<Account> findByClient(Long clientId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Account> q = em.createQuery(
                    "SELECT a FROM Account a WHERE a.client.id = :cid ORDER BY a.dateOuverture DESC",
                    Account.class);
            q.setParameter("cid", clientId);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Account> search(String search, int page, int size) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT a FROM Account a JOIN a.client c WHERE "
                    + "(:search IS NULL OR :search = '' OR "
                    + " LOWER(a.numeroCompte) LIKE :like OR LOWER(c.nom) LIKE :like "
                    + " OR LOWER(c.prenom) LIKE :like) "
                    + "ORDER BY a.dateOuverture DESC";
            TypedQuery<Account> q = em.createQuery(jpql, Account.class);
            q.setParameter("search", search);
            q.setParameter("like", "%" + (search == null ? "" : search.toLowerCase()) + "%");
            q.setFirstResult(page * size);
            q.setMaxResults(size);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public long countSearch(String search) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT COUNT(a) FROM Account a JOIN a.client c WHERE "
                    + "(:search IS NULL OR :search = '' OR "
                    + " LOWER(a.numeroCompte) LIKE :like OR LOWER(c.nom) LIKE :like "
                    + " OR LOWER(c.prenom) LIKE :like)";
            TypedQuery<Long> q = em.createQuery(jpql, Long.class);
            q.setParameter("search", search);
            q.setParameter("like", "%" + (search == null ? "" : search.toLowerCase()) + "%");
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(a) FROM Account a", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    /** Bonus 3 - Nombre de comptes par statut (dashboard amélioré). */
    public long countByStatut(com.microbank.model.CompteStatut statut) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> q = em.createQuery(
                    "SELECT COUNT(a) FROM Account a WHERE a.statut = :statut", Long.class);
            q.setParameter("statut", statut);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    /** Bonus 3 - Répartition des comptes par type (COURANT/EPARGNE). */
    public List<Object[]> countByType() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a.type, COUNT(a) FROM Account a GROUP BY a.type", Object[].class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Bonus 3 - Top 5 clients par solde total (dashboard amélioré). */
    public List<Object[]> top5ClientsBySolde() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c.nom, c.prenom, SUM(a.solde) as total FROM Account a JOIN a.client c "
                    + "WHERE a.statut = com.microbank.model.CompteStatut.ACTIF "
                    + "GROUP BY c.id, c.nom, c.prenom ORDER BY total DESC", Object[].class)
                    .setMaxResults(5)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public java.math.BigDecimal sumSoldes() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            java.math.BigDecimal sum = em.createQuery(
                    "SELECT COALESCE(SUM(a.solde), 0) FROM Account a WHERE a.statut = com.microbank.model.CompteStatut.ACTIF",
                    java.math.BigDecimal.class).getSingleResult();
            return sum;
        } finally {
            em.close();
        }
    }

    public void save(Account account) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (account.getId() == null) {
                em.persist(account);
            } else {
                em.merge(account);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
