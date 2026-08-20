package com.microbank.dao;

import com.microbank.model.Client;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ClientDAO {

    public Client findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Client.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Recherche paginée sur nom / prénom / téléphone / numéro de pièce.
     * La pagination est faite par JPA (setFirstResult / setMaxResults),
     * jamais en mémoire.
     */
    public List<Client> search(String search, int page, int size) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT c FROM Client c WHERE "
                    + "(:search IS NULL OR :search = '' OR "
                    + " LOWER(c.nom) LIKE :like OR LOWER(c.prenom) LIKE :like "
                    + " OR c.telephone LIKE :like OR c.numeroPiece LIKE :like) "
                    + "ORDER BY c.nom, c.prenom";
            TypedQuery<Client> q = em.createQuery(jpql, Client.class);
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
            String jpql = "SELECT COUNT(c) FROM Client c WHERE "
                    + "(:search IS NULL OR :search = '' OR "
                    + " LOWER(c.nom) LIKE :like OR LOWER(c.prenom) LIKE :like "
                    + " OR c.telephone LIKE :like OR c.numeroPiece LIKE :like)";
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
            return em.createQuery("SELECT COUNT(c) FROM Client c", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    public void save(Client client) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (client.getId() == null) {
                em.persist(client);
            } else {
                em.merge(client);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Client c = em.find(Client.class, id);
            if (c != null) {
                em.remove(c);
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
