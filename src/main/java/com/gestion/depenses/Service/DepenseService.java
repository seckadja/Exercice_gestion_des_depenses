package com.gestion.depenses.Service;



import com.gestion.depenses.DAO.CategorieDAO;
import com.gestion.depenses.DAO.DepenseDAO;
import com.gestion.depenses.Model.Categorie;
import com.gestion.depenses.Model.Depense;
import com.gestion.depenses.Model.Utilisateur;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DepenseService {

    private final DepenseDAO depenseDAO = new DepenseDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    public Depense ajouter(Long utilisateurId, BigDecimal montant, LocalDate date,
                           String description, Long categorieId, String lieu, String moyenPaiement,
                           Utilisateur utilisateur) {
        valider(montant, date, description, categorieId, utilisateurId);

        Categorie cat = categorieDAO.trouverParId(categorieId)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable."));

        if (!cat.getUtilisateur().getId().equals(utilisateurId)) {
            throw new SecurityException("Catégorie non autorisée.");
        }

        Depense d = new Depense(montant, date, description, cat, utilisateur);
        d.setLieu(lieu);
        d.setMoyenPaiement(moyenPaiement);
        depenseDAO.ajouter(d);
        return d;
    }

    public Depense modifier(Long depenseId, Long utilisateurId, BigDecimal montant, LocalDate date,
                            String description, Long categorieId, String lieu, String moyenPaiement) {
        Depense d = depenseDAO.trouverParId(depenseId)
                .orElseThrow(() -> new IllegalArgumentException("Dépense introuvable."));

        if (!d.getUtilisateur().getId().equals(utilisateurId)) {
            throw new SecurityException("Accès non autorisé.");
        }

        valider(montant, date, description, categorieId, utilisateurId);

        Categorie cat = categorieDAO.trouverParId(categorieId)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable."));

        d.setMontant(montant);
        d.setDate(date);
        d.setDescription(description);
        d.setCategorie(cat);
        d.setLieu(lieu);
        d.setMoyenPaiement(moyenPaiement);
        depenseDAO.modifier(d);
        return d;
    }

    public void supprimer(Long depenseId, Long utilisateurId) {
        Depense d = depenseDAO.trouverParId(depenseId)
                .orElseThrow(() -> new IllegalArgumentException("Dépense introuvable."));
        if (!d.getUtilisateur().getId().equals(utilisateurId)) {
            throw new SecurityException("Accès non autorisé.");
        }
        depenseDAO.supprimer(depenseId);
    }

    public Optional<Depense> trouverParId(Long id, Long utilisateurId) {
        Optional<Depense> d = depenseDAO.trouverParId(id);
        if (d.isPresent() && !d.get().getUtilisateur().getId().equals(utilisateurId)) {
            throw new SecurityException("Accès non autorisé.");
        }
        return d;
    }

    public List<Depense> lister(Long utilisateurId, LocalDate dateDebut, LocalDate dateFin,
                                Long categorieId, BigDecimal montantMin, BigDecimal montantMax,
                                String motCle, String tri, int page, int taille) {
        return depenseDAO.listerAvecFiltres(utilisateurId, dateDebut, dateFin,
                categorieId, montantMin, montantMax, motCle, tri, page, taille);
    }

    public long compter(Long utilisateurId, LocalDate dateDebut, LocalDate dateFin,
                        Long categorieId, BigDecimal montantMin, BigDecimal montantMax, String motCle) {
        return depenseDAO.compterAvecFiltres(utilisateurId, dateDebut, dateFin,
                categorieId, montantMin, montantMax, motCle);
    }

    public BigDecimal totalParPeriode(Long utilisateurId, LocalDate debut, LocalDate fin) {
        return depenseDAO.totalParPeriode(utilisateurId, debut, fin);
    }

    public List<Object[]> totalParCategorie(Long utilisateurId, LocalDate debut, LocalDate fin) {
        return depenseDAO.totalParCategorie(utilisateurId, debut, fin);
    }

    public List<Object[]> evolutionMensuelle(Long utilisateurId, int annee) {
        return depenseDAO.evolutionMensuelle(utilisateurId, annee);
    }

    private void valider(BigDecimal montant, LocalDate date, String description,
                         Long categorieId, Long utilisateurId) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Le montant doit être supérieur à 0.");
        if (date == null)
            throw new IllegalArgumentException("La date est obligatoire.");
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("La description est obligatoire.");
        if (categorieId == null)
            throw new IllegalArgumentException("La catégorie est obligatoire.");
    }
}
