<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inscription — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; }
    </style>
</head>
<body class="d-flex align-items-center justify-content-center py-5">
<div class="container" style="max-width:460px">
    <div class="card shadow-lg border-0 p-4">
        <div class="text-center mb-4">
            <h1 class="display-5">Monaie</h1>
            <h4 class="fw-bold">Créer un compte</h4>
        </div>

        <c:if test="${not empty erreur}">
            <div class="alert alert-danger">${erreur}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/auth/register" method="post">
            <div class="mb-3">
                <label class="form-label fw-semibold">Nom d'affichage</label>
                <input type="text" name="nomAffichage" class="form-control form-control-lg"
                       placeholder="Jean Dupont" required>
            </div>
            <div class="mb-3">
                <label class="form-label fw-semibold">Email</label>
                <input type="email" name="email" class="form-control form-control-lg"
                       placeholder="votre@email.com" required>
            </div>
            <div class="mb-4">
                <label class="form-label fw-semibold">Mot de passe</label>
                <input type="password" name="motDePasse" class="form-control form-control-lg"
                       placeholder="Minimum 6 caractères" required minlength="6">
                <div class="form-text">Au moins 6 caractères.</div>
            </div>
            <button type="submit" class="btn btn-primary btn-lg w-100">Créer mon compte</button>
        </form>

        <div class="text-center mt-3">
            <span class="text-muted small">Déjà un compte ?</span>
            <a href="${pageContext.request.contextPath}/auth/login" class="small fw-semibold">
                Se connecter
            </a>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
