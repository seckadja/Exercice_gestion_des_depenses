package com.gestion.depenses.Controller;



import com.gestion.depenses.Model.Utilisateur;
import com.gestion.depenses.Service.UtilisateurService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/profil/*")
public class ProfileServelet extends HttpServlet {

    private final UtilisateurService service = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/profil/index.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
        String nomAffichage = req.getParameter("nomAffichage");
        String devise = req.getParameter("devise");

        try {
            service.mettreAJourProfil(u.getId(), nomAffichage, devise);
            // Rafraîchir la session
            Optional<Utilisateur> updated = service.trouverParId(u.getId());
            updated.ifPresent(ul -> req.getSession().setAttribute("utilisateur", ul));
            req.setAttribute("success", "Profil mis à jour avec succès.");
        } catch (Exception e) {
            req.setAttribute("erreur", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/profil/index.jsp").forward(req, resp);
    }
}

