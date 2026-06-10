package com.gestion.depenses.Controller;



import com.gestion.depenses.Model.Categorie;
import com.gestion.depenses.Model.Utilisateur;
import com.gestion.depenses.Service.Categorieservice;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet("/categories/*")
public class CategorieServelet extends HttpServlet {

    private final Categorieservice categorieService = new Categorieservice();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if (path == null) path = "/list";
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");

        switch (path) {
            case "/list", "/" -> handleList(req, resp, u);
            case "/edit"      -> handleEditForm(req, resp, u);
            case "/delete"    -> handleDelete(req, resp, u);
            default           -> resp.sendRedirect(req.getContextPath() + "/categories/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if (path == null) path = "/list";
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");

        switch (path) {
            case "/add"  -> handleAdd(req, resp, u);
            case "/edit" -> handleEdit(req, resp, u);
            default      -> resp.sendRedirect(req.getContextPath() + "/categories/list");
        }
    }

    private void handleList(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws ServletException, IOException {
        List<Categorie> categories = categorieService.lister(u.getId());
        req.setAttribute("categories", categories);
        req.getRequestDispatcher("/WEB-INF/views/categories/list.jsp").forward(req, resp);
    }

    private void handleEditForm(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws ServletException, IOException {
        Long id = parseLong(req.getParameter("id"));
        Optional<Categorie> c = categorieService.trouverParId(id);
        if (c.isEmpty() || !c.get().getUtilisateur().getId().equals(u.getId())) {
            resp.sendRedirect(req.getContextPath() + "/categories/list");
            return;
        }
        req.setAttribute("categorie", c.get());
        req.getRequestDispatcher("/WEB-INF/views/categories/edit.jsp").forward(req, resp);
    }

    private void handleAdd(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws IOException, ServletException {
        String nom   = req.getParameter("nom");
        String icone = req.getParameter("icone");
        try {
            categorieService.ajouter(nom, icone, u);
            resp.sendRedirect(req.getContextPath() + "/categories/list?success=added");
        } catch (Exception e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("categories", categorieService.lister(u.getId()));
            req.getRequestDispatcher("/WEB-INF/views/categories/list.jsp").forward(req, resp);
        }
    }

    private void handleEdit(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws IOException, ServletException {
        Long id      = parseLong(req.getParameter("id"));
        String nom   = req.getParameter("nom");
        String icone = req.getParameter("icone");
        try {
            categorieService.modifier(id, u.getId(), nom, icone);
            resp.sendRedirect(req.getContextPath() + "/categories/list?success=updated");
        } catch (Exception e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/categories/edit.jsp").forward(req, resp);
        }
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws IOException {
        Long id = parseLong(req.getParameter("id"));
        try {
            categorieService.supprimer(id, u.getId());
            resp.sendRedirect(req.getContextPath() + "/categories/list?success=deleted");
        } catch (IllegalStateException e) {
            resp.sendRedirect(req.getContextPath() + "/categories/list?erreur=utilisee");
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/categories/list?erreur=" + e.getMessage());
        }
    }

    private Long parseLong(String s) {
        try { return (s != null && !s.isBlank()) ? Long.parseLong(s) : null; }
        catch (Exception e) { return null; }
    }
}

