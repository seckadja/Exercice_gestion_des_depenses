package com.gestion.depenses.Controller;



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
import java.time.Year;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServelet extends HttpServlet {

    private final DepenseService depenseService = new DepenseService();
    private final Categorieservice categorieService = new Categorieservice();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");

        // Période: ce mois par défaut
        LocalDate debut = LocalDate.now().withDayOfMonth(1);
        LocalDate fin   = LocalDate.now();

        String periode = req.getParameter("periode");
        if ("semaine".equals(periode)) {
            debut = LocalDate.now().minusDays(6);
        } else if ("annee".equals(periode)) {
            debut = LocalDate.now().withDayOfYear(1);
        } else if ("custom".equals(periode)) {
            try {
                debut = LocalDate.parse(req.getParameter("debut"));
                fin   = LocalDate.parse(req.getParameter("fin"));
            } catch (Exception ignored) {}
        }

        BigDecimal totalPeriode = depenseService.totalParPeriode(u.getId(), debut, fin);
        List<Object[]> parCategorie = depenseService.totalParCategorie(u.getId(), debut, fin);
        List<Object[]> evolution = depenseService.evolutionMensuelle(u.getId(), Year.now().getValue());

        // Total mois précédent pour comparer
        LocalDate debutMoisPrec = debut.minusMonths(1).withDayOfMonth(1);
        LocalDate finMoisPrec   = debut.minusDays(1);
        BigDecimal totalMoisPrec = depenseService.totalParPeriode(u.getId(), debutMoisPrec, finMoisPrec);

        req.setAttribute("totalPeriode", totalPeriode);
        req.setAttribute("totalMoisPrec", totalMoisPrec);
        req.setAttribute("parCategorie", parCategorie);
        req.setAttribute("evolution", evolution);
        req.setAttribute("periode", periode != null ? periode : "mois");
        req.setAttribute("debut", debut);
        req.setAttribute("fin", fin);
        req.setAttribute("categories", categorieService.lister(u.getId()));

        req.getRequestDispatcher("/WEB-INF/views/dashboard/index.jsp").forward(req, resp);
    }
}
