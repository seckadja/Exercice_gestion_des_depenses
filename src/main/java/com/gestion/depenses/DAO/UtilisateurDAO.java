package com.gestion.depenses.DAO;

import com.gestion.depenses.config.JPAFactory;
import com.gestion.depenses.Model.Utilisateur;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.Optional;

public class UtilisateurDAO {

    public void ajouter(Utilisateur utilisateur) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(utilisateur);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void modifier(Utilisateur utilisateur) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(utilisateur);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Utilisateur> trouverParEmail(String email) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            Utilisateur u = em.createQuery("SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(u);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public Optional<Utilisateur> trouverParId(Long id) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            Utilisateur u = em.find(Utilisateur.class, id);
            return Optional.ofNullable(u);
        } finally {
            em.close();
        }
    }

    public Optional<Utilisateur> trouverParTokenReset(String token) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            Utilisateur u = em.createQuery(
                            "SELECT u FROM Utilisateur u WHERE u.tokenReset = :token", Utilisateur.class)
                    .setParameter("token", token)
                    .getSingleResult();
            return Optional.of(u);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    public boolean emailExiste(String email) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(u) FROM Utilisateur u WHERE u.email = :email", Long.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}