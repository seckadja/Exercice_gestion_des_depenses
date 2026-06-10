package com.gestion.depenses.Controller;



import com.gestion.depenses.Model.Depense;
import com.gestion.depenses.Model.Utilisateur;
import com.gestion.depenses.Service.Categorieservice;
import com.gestion.depenses.Service.DepenseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@WebServlet("/depenses/*")
public class DepenseServelet extends HttpServlet {

    private final DepenseService depenseService = new DepenseService();
    private final Categorieservice categorieService = new Categorieservice();

    private static final int TAILLE_PAGE = 10;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if (path == null) path = "/list";

        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");

        switch (path) {
            case "/list", "/" -> handleList(req, resp, u);
            case "/add"       -> handleAddForm(req, resp, u);
            case "/edit"      -> handleEditForm(req, resp, u);
            case "/delete"    -> handleDelete(req, resp, u);
            default           -> resp.sendRedirect(req.getContextPath() + "/depenses/list");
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
            default      -> resp.sendRedirect(req.getContextPath() + "/depenses/list");
        }
    }

    private void handleList(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws ServletException, IOException {

        // Filtres
        LocalDate dateDebut = parseDate(req.getParameter("dateDebut"));
        LocalDate dateFin   = parseDate(req.getParameter("dateFin"));
        Long categorieId    = parseLong(req.getParameter("categorieId"));
        BigDecimal montantMin = parseBigDecimal(req.getParameter("montantMin"));
        BigDecimal montantMax = parseBigDecimal(req.getParameter("montantMax"));
        String motCle = req.getParameter("motCle");
        String tri = req.getParameter("tri");
        int page = parseIntOr(req.getParameter("page"), 1);

        // Filtre période rapide
        String periode = req.getParameter("periode");
        if ("aujourd_hui".equals(periode)) {
            dateDebut = dateFin = LocalDate.now();
        } else if ("semaine".equals(periode)) {
            dateDebut = LocalDate.now().minusDays(6);
            dateFin = LocalDate.now();
        } else if ("mois".equals(periode)) {
            dateDebut = LocalDate.now().withDayOfMonth(1);
            dateFin = LocalDate.now();
        }

        List<Depense> depenses = depenseService.lister(u.getId(), dateDebut, dateFin,
                categorieId, montantMin, montantMax, motCle, tri, page, TAILLE_PAGE);
        long total = depenseService.compter(u.getId(), dateDebut, dateFin,
                categorieId, montantMin, montantMax, motCle);
        int totalPages = (int) Math.ceil((double) total / TAILLE_PAGE);

        req.setAttribute("depenses", depenses);
        req.setAttribute("total", total);
        req.setAttribute("page", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("categories", categorieService.lister(u.getId()));
        req.setAttribute("filtres", req.getParameterMap());
        req.getRequestDispatcher("/WEB-INF/views/depenses/list.jsp").forward(req, resp);
    }

    private void handleAddForm(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws ServletException, IOException {
        req.setAttribute("categories", categorieService.lister(u.getId()));
        req.setAttribute("today", LocalDate.now().toString());
        req.getRequestDispatcher("/WEB-INF/views/depenses/add.jsp").forward(req, resp);
    }

    private void handleEditForm(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws ServletException, IOException {
        Long id = parseLong(req.getParameter("id"));
        Optional<Depense> d = depenseService.trouverParId(id, u.getId());
        if (d.isEmpty()) { resp.sendRedirect(req.getContextPath() + "/depenses/list"); return; }

        req.setAttribute("depense", d.get());
        req.setAttribute("categories", categorieService.lister(u.getId()));
        req.getRequestDispatcher("/WEB-INF/views/depenses/edit.jsp").forward(req, resp);
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws IOException {
        Long id = parseLong(req.getParameter("id"));
        try {
            depenseService.supprimer(id, u.getId());
            resp.sendRedirect(req.getContextPath() + "/depenses/list?success=deleted");
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/depenses/list?erreur=" + e.getMessage());
        }
    }

    private void handleAdd(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws IOException, ServletException {
        try {
            BigDecimal montant   = parseBigDecimal(req.getParameter("montant"));
            LocalDate date       = parseDate(req.getParameter("date"));
            String description   = req.getParameter("description");
            Long categorieId     = parseLong(req.getParameter("categorieId"));
            String lieu          = req.getParameter("lieu");
            String moyenPaiement = req.getParameter("moyenPaiement");

            depenseService.ajouter(u.getId(), montant, date, description, categorieId, lieu, moyenPaiement, u);
            resp.sendRedirect(req.getContextPath() + "/depenses/list?success=added");
        } catch (Exception e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("categories", categorieService.lister(u.getId()));
            req.getRequestDispatcher("/WEB-INF/views/depenses/add.jsp").forward(req, resp);
        }
    }

    private void handleEdit(HttpServletRequest req, HttpServletResponse resp, Utilisateur u)
            throws IOException, ServletException {
        try {
            Long id              = parseLong(req.getParameter("id"));
            BigDecimal montant   = parseBigDecimal(req.getParameter("montant"));
            LocalDate date       = parseDate(req.getParameter("date"));
            String description   = req.getParameter("description");
            Long categorieId     = parseLong(req.getParameter("categorieId"));
            String lieu          = req.getParameter("lieu");
            String moyenPaiement = req.getParameter("moyenPaiement");

            depenseService.modifier(id, u.getId(), montant, date, description, categorieId, lieu, moyenPaiement);
            resp.sendRedirect(req.getContextPath() + "/depenses/list?success=updated");
        } catch (Exception e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("categories", categorieService.lister(u.getId()));
            req.getRequestDispatcher("/WEB-INF/views/depenses/edit.jsp").forward(req, resp);
        }
    }

    // Helpers
    private LocalDate parseDate(String s) {
        try { return (s != null && !s.isBlank()) ? LocalDate.parse(s) : null; }
        catch (Exception e) { return null; }
    }
    private Long parseLong(String s) {
        try { return (s != null && !s.isBlank()) ? Long.parseLong(s) : null; }
        catch (Exception e) { return null; }
    }
    private BigDecimal parseBigDecimal(String s) {
        try { return (s != null && !s.isBlank()) ? new BigDecimal(s) : null; }
        catch (Exception e) { return null; }
    }
    private int parseIntOr(String s, int defaut) {
        try { return (s != null && !s.isBlank()) ? Integer.parseInt(s) : defaut; }
        catch (Exception e) { return defaut; }
    }
}