<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mon profil — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>body { background-color: #f8f9fa; }</style>
</head>
<body>
<%@ include file="../navbar.jsp" %>
<div class="container py-4" style="max-width:500px">
    <h2 class="fw-bold mb-4"> Mon profil</h2>

    <c:if test="${not empty success}">
        <div class="alert alert-success">${success}</div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-danger">${erreur}</div>
    </c:if>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-4">
            <div class="text-center mb-4">
                <div class="display-3">Utilisateur</div>
                <h5>${sessionScope.utilisateur.email}</h5>
            </div>
            <form action="${pageContext.request.contextPath}/profil" method="post" class="row g-3">
                <div class="col-12">
                    <label class="form-label fw-semibold">Nom d'affichage</label>
                    <input type="text" name="nomAffichage" class="form-control"
                           value="${sessionScope.utilisateur.nomAffichage}" required>
                </div>
                <div class="col-12">
                    <label class="form-label fw-semibold">Devise</label>
                    <select name="devise" class="form-select">
                        <option value="CFA"  ${sessionScope.utilisateur.devise eq 'CFA'?'selected':''}>CFA</option>
                        <option value="EUR"  ${sessionScope.utilisateur.devise eq 'EUR'?'selected':''}>€ EUR</option>
                        <option value="USD"  ${sessionScope.utilisateur.devise eq 'USD'?'selected':''}>$ USD</option>
                        <option value="GBP"  ${sessionScope.utilisateur.devise eq 'GBP'?'selected':''}>£ GBP</option>
                        <option value="MAD"  ${sessionScope.utilisateur.devise eq 'MAD'?'selected':''}>MAD</option>
                    </select>
                </div>
                <div class="col-12">
                    <button type="submit" class="btn btn-primary w-100"> Mettre à jour</button>
                </div>
            </form>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
