package com.microbank.dao;

import com.microbank.model.Agence;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class AgenceDAO {

    public Agence findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Agence.class, id);
        } finally {
            em.close();
        }
    }

    public List<Agence> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Agence> q = em.createQuery("SELECT a FROM Agence a ORDER BY a.nom", Agence.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public void save(Agence agence) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (agence.getId() == null) {
                em.persist(agence);
            } else {
                em.merge(agence);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** Nombre de comptes rattachés à une agence (évite l'accès à une collection LAZY en JSP). */
    public long countComptes(Long agenceId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> q = em.createQuery(
                    "SELECT COUNT(a) FROM Account a WHERE a.agence.id = :aid", Long.class);
            q.setParameter("aid", agenceId);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }
}
