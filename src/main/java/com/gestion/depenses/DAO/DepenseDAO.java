package com.gestion.depenses.DAO;



import com.gestion.depenses.config.JPAFactory;
import com.gestion.depenses.Model.Depense;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DepenseDAO {

    public void ajouter(Depense depense) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(depense);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void modifier(Depense depense) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(depense);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void supprimer(Long id) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            em.getTransaction().begin();
            Depense d = em.find(Depense.class, id);
            if (d != null) {
                d.setSupprime(true);
                em.merge(d);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Depense> trouverParId(Long id) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Depense.class, id));
        } finally {
            em.close();
        }
    }

    public List<Depense> listerAvecFiltres(Long utilisateurId, LocalDate dateDebut, LocalDate dateFin,
                                           Long categorieId, BigDecimal montantMin, BigDecimal montantMax,
                                           String motCle, String tri, int page, int taille) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT d FROM Depense d WHERE d.utilisateur.id = :uid AND d.supprime = false");
            Map<String, Object> params = new HashMap<>();
            params.put("uid", utilisateurId);

            if (dateDebut != null) { jpql.append(" AND d.date >= :dateDebut"); params.put("dateDebut", dateDebut); }
            if (dateFin != null)   { jpql.append(" AND d.date <= :dateFin");   params.put("dateFin", dateFin); }
            if (categorieId != null) { jpql.append(" AND d.categorie.id = :catId"); params.put("catId", categorieId); }
            if (montantMin != null) { jpql.append(" AND d.montant >= :montantMin"); params.put("montantMin", montantMin); }
            if (montantMax != null) { jpql.append(" AND d.montant <= :montantMax"); params.put("montantMax", montantMax); }
            if (motCle != null && !motCle.isBlank()) {
                jpql.append(" AND LOWER(d.description) LIKE :motCle");
                params.put("motCle", "%" + motCle.toLowerCase() + "%");
            }

            jpql.append(" ORDER BY ");
            switch (tri != null ? tri : "date_desc") {
                case "montant_asc"  -> jpql.append("d.montant ASC");
                case "montant_desc" -> jpql.append("d.montant DESC");
                case "date_asc"     -> jpql.append("d.date ASC");
                default             -> jpql.append("d.date DESC");
            }

            TypedQuery<Depense> query = em.createQuery(jpql.toString(), Depense.class);
            params.forEach(query::setParameter);
            query.setFirstResult((page - 1) * taille);
            query.setMaxResults(taille);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public long compterAvecFiltres(Long utilisateurId, LocalDate dateDebut, LocalDate dateFin,
                                   Long categorieId, BigDecimal montantMin, BigDecimal montantMax, String motCle) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(d) FROM Depense d WHERE d.utilisateur.id = :uid AND d.supprime = false");
            Map<String, Object> params = new HashMap<>();
            params.put("uid", utilisateurId);

            if (dateDebut != null) { jpql.append(" AND d.date >= :dateDebut"); params.put("dateDebut", dateDebut); }
            if (dateFin != null)   { jpql.append(" AND d.date <= :dateFin");   params.put("dateFin", dateFin); }
            if (categorieId != null) { jpql.append(" AND d.categorie.id = :catId"); params.put("catId", categorieId); }
            if (montantMin != null) { jpql.append(" AND d.montant >= :montantMin"); params.put("montantMin", montantMin); }
            if (montantMax != null) { jpql.append(" AND d.montant <= :montantMax"); params.put("montantMax", montantMax); }
            if (motCle != null && !motCle.isBlank()) {
                jpql.append(" AND LOWER(d.description) LIKE :motCle");
                params.put("motCle", "%" + motCle.toLowerCase() + "%");
            }

            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
            params.forEach(query::setParameter);
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }

    public BigDecimal totalParPeriode(Long utilisateurId, LocalDate dateDebut, LocalDate dateFin) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            BigDecimal total = em.createQuery(
                            "SELECT COALESCE(SUM(d.montant), 0) FROM Depense d " +
                                    "WHERE d.utilisateur.id = :uid AND d.supprime = false " +
                                    "AND d.date BETWEEN :debut AND :fin", BigDecimal.class)
                    .setParameter("uid", utilisateurId)
                    .setParameter("debut", dateDebut)
                    .setParameter("fin", dateFin)
                    .getSingleResult();
            return total;
        } finally {
            em.close();
        }
    }

    public List<Object[]> totalParCategorie(Long utilisateurId, LocalDate dateDebut, LocalDate dateFin) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT d.categorie.nom, d.categorie.icone, SUM(d.montant) FROM Depense d " +
                                    "WHERE d.utilisateur.id = :uid AND d.supprime = false " +
                                    "AND d.date BETWEEN :debut AND :fin " +
                                    "GROUP BY d.categorie.nom, d.categorie.icone ORDER BY SUM(d.montant) DESC", Object[].class)
                    .setParameter("uid", utilisateurId)
                    .setParameter("debut", dateDebut)
                    .setParameter("fin", dateFin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Object[]> evolutionMensuelle(Long utilisateurId, int annee) {
        EntityManager em = JPAFactory.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT MONTH(d.date), SUM(d.montant) FROM Depense d " +
                                    "WHERE d.utilisateur.id = :uid AND d.supprime = false AND YEAR(d.date) = :annee " +
                                    "GROUP BY MONTH(d.date) ORDER BY MONTH(d.date)", Object[].class)
                    .setParameter("uid", utilisateurId)
                    .setParameter("annee", annee)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
