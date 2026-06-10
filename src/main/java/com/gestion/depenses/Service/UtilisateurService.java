package com.gestion.depenses.Service;



import com.gestion.depenses.DAO.CategorieDAO;
import com.gestion.depenses.DAO.UtilisateurDAO;
import com.gestion.depenses.Model.Categorie;
import com.gestion.depenses.Model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    private static final List<String[]> CATEGORIES_DEFAUT = List.of(
            new String[]{"Transport"},
            new String[]{"Nourriture"},
            new String[]{"Loyer"},
            new String[]{"Divertissement"},
            new String[]{"Santé"},
            new String[]{"Shopping"},
            new String[]{"Autres"}
    );

    public Utilisateur inscrire(String email, String motDePasse, String nomAffichage) {
        if (utilisateurDAO.emailExiste(email)) {
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }
        if (motDePasse == null || motDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }

        String hash = BCrypt.hashpw(motDePasse, BCrypt.gensalt());
        Utilisateur u = new Utilisateur(email, hash, nomAffichage);
        utilisateurDAO.ajouter(u);

        // Créer les catégories par défaut
        for (String[] cat : CATEGORIES_DEFAUT) {
            categorieDAO.ajouter(new Categorie(cat[0], cat[1], u));
        }

        return u;
    }

    public Optional<Utilisateur> connecter(String email, String motDePasse) {
        Optional<Utilisateur> opt = utilisateurDAO.trouverParEmail(email);
        if (opt.isPresent() && BCrypt.checkpw(motDePasse, opt.get().getMotDePasse())) {
            return opt;
        }
        return Optional.empty();
    }

    public String genererTokenReset(String email) {
        Optional<Utilisateur> opt = utilisateurDAO.trouverParEmail(email);
        if (opt.isEmpty()) throw new IllegalArgumentException("Email introuvable.");

        String token = UUID.randomUUID().toString();
        Utilisateur u = opt.get();
        u.setTokenReset(token);
        u.setTokenExpiration(LocalDateTime.now().plusHours(1));
        utilisateurDAO.modifier(u);
        return token;
    }

    public void reinitialiserMotDePasse(String token, String nouveauMotDePasse) {
        Optional<Utilisateur> opt = utilisateurDAO.trouverParTokenReset(token);
        if (opt.isEmpty()) throw new IllegalArgumentException("Token invalide.");

        Utilisateur u = opt.get();
        if (u.getTokenExpiration().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expiré.");
        }
        if (nouveauMotDePasse == null || nouveauMotDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }

        u.setMotDePasse(BCrypt.hashpw(nouveauMotDePasse, BCrypt.gensalt()));
        u.setTokenReset(null);
        u.setTokenExpiration(null);
        utilisateurDAO.modifier(u);
    }

    public void mettreAJourProfil(Long userId, String nomAffichage, String devise) {
        Optional<Utilisateur> opt = utilisateurDAO.trouverParId(userId);
        if (opt.isEmpty()) throw new IllegalArgumentException("Utilisateur introuvable.");

        Utilisateur u = opt.get();
        if (nomAffichage != null && !nomAffichage.isBlank()) u.setNomAffichage(nomAffichage);
        if (devise != null && !devise.isBlank()) u.setDevise(devise);
        utilisateurDAO.modifier(u);
    }

    public Optional<Utilisateur> trouverParId(Long id) {
        return utilisateurDAO.trouverParId(id);
    }
}
