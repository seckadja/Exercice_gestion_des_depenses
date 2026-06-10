package com.gestion.depenses.Service;



import com.gestion.depenses.DAO.CategorieDAO;
import com.gestion.depenses.Model.Categorie;
import com.gestion.depenses.Model.Utilisateur;

import java.util.List;
import java.util.Optional;

public class Categorieservice {

    private final CategorieDAO categorieDAO = new CategorieDAO();

    public Categorie ajouter(String nom, String icone, Utilisateur utilisateur) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
        Categorie c = new Categorie(nom, utilisateur);
        categorieDAO.ajouter(c);
        return c;
    }

    public Categorie modifier(Long id, Long utilisateurId, String nom, String icone) {
        Categorie c = categorieDAO.trouverParId(id)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable."));
        if (!c.getUtilisateur().getId().equals(utilisateurId))
            throw new SecurityException("Accès non autorisé.");
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("Le nom est obligatoire.");
        c.setNom(nom);
        if (icone != null && !icone.isBlank()) c.setIcone(icone);
        categorieDAO.modifier(c);
        return c;
    }

    public void supprimer(Long id, Long utilisateurId) {
        Categorie c = categorieDAO.trouverParId(id)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable."));
        if (!c.getUtilisateur().getId().equals(utilisateurId))
            throw new SecurityException("Accès non autorisé.");
        if (categorieDAO.estUtilisee(id))
            throw new IllegalStateException("Cette catégorie est utilisée par des dépenses.");
        categorieDAO.supprimer(id);
    }

    public List<Categorie> lister(Long utilisateurId) {
        return categorieDAO.listerParUtilisateur(utilisateurId);
    }

    public Optional<Categorie> trouverParId(Long id) {
        return categorieDAO.trouverParId(id);
    }
}
