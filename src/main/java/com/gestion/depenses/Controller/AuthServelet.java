package com.gestion.depenses.Controller;



import com.gestion.depenses.Model.Utilisateur;
import com.gestion.depenses.Service.UtilisateurService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/auth/*")
public class AuthServelet extends HttpServlet {

    private final UtilisateurService service = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if (path == null) path = "/login";

        switch (path) {
            case "/login"    -> req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            case "/register" -> req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            case "/logout"   -> {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                resp.sendRedirect(req.getContextPath() + "/auth/login");
            }
            case "/forgot-password" -> req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            case "/reset-password"  -> {
                req.setAttribute("token", req.getParameter("token"));
                req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, resp);
            }
            default -> resp.sendRedirect(req.getContextPath() + "/auth/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if (path == null) path = "/login";

        switch (path) {
            case "/login"    -> handleLogin(req, resp);
            case "/register" -> handleRegister(req, resp);
            case "/forgot-password" -> handleForgotPassword(req, resp);
            case "/reset-password"  -> handleResetPassword(req, resp);
            default -> resp.sendRedirect(req.getContextPath() + "/auth/login");
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");

        try {
            Optional<Utilisateur> opt = service.connecter(email, motDePasse);
            if (opt.isPresent()) {
                HttpSession session = req.getSession(true);
                session.setAttribute("utilisateur", opt.get());
                session.setMaxInactiveInterval(30 * 60); // 30 min
                resp.sendRedirect(req.getContextPath() + "/dashboard");
            } else {
                req.setAttribute("erreur", "Email ou mot de passe incorrect.");
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("erreur", "Erreur lors de la connexion.");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");
        String nomAffichage = req.getParameter("nomAffichage");

        try {
            Utilisateur u = service.inscrire(email, motDePasse, nomAffichage);
            HttpSession session = req.getSession(true);
            session.setAttribute("utilisateur", u);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        }
    }

    private void handleForgotPassword(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String email = req.getParameter("email");
        try {
            String token = service.genererTokenReset(email);

            req.setAttribute("message", "Lien de réinitialisation (dev): " +
                    req.getContextPath() + "/auth/reset-password?token=" + token);
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
        }
    }

    private void handleResetPassword(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String token = req.getParameter("token");
        String motDePasse = req.getParameter("motDePasse");
        try {
            service.reinitialiserMotDePasse(token, motDePasse);
            resp.sendRedirect(req.getContextPath() + "/auth/login?reset=success");
        } catch (Exception e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("token", token);
            req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, resp);
        }
    }
}
