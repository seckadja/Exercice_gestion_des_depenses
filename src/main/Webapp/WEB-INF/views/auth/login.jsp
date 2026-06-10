<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; }
        .card { border-radius: 1rem; }
    </style>
</head>
<body class="d-flex align-items-center justify-content-center">
<div class="container" style="max-width:420px">
    <div class="card shadow-lg border-0 p-4">
        <div class="text-center mb-4">
            <h1 class="display-5"></h1>
            <h4 class="fw-bold">DepensesApp</h4>
            <p class="text-muted">Connectez-vous à votre compte</p>
        </div>

        <c:if test="${not empty erreur}">
            <div class="alert alert-danger">${erreur}</div>
        </c:if>
        <c:if test="${param.reset eq 'success'}">
            <div class="alert alert-success">Mot de passe réinitialisé avec succès !</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/auth/login" method="post">
            <div class="mb-3">
                <label class="form-label fw-semibold">Email</label>
                <input type="email" name="email" class="form-control form-control-lg"
                       placeholder="votre@email.com" required autofocus>
            </div>
            <div class="mb-4">
                <label class="form-label fw-semibold">Mot de passe</label>
                <input type="password" name="motDePasse" class="form-control form-control-lg"
                       placeholder="••••••••" required>
            </div>
            <button type="submit" class="btn btn-primary btn-lg w-100">Se connecter</button>
        </form>

        <hr>
        <div class="text-center">
            <a href="${pageContext.request.contextPath}/auth/forgot-password" class="text-muted small">
                Mot de passe oublié ?
            </a>
        </div>
        <div class="text-center mt-2">
            <span class="text-muted small">Pas encore de compte ?</span>
            <a href="${pageContext.request.contextPath}/auth/register" class="small fw-semibold">
                S'inscrire
            </a>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
