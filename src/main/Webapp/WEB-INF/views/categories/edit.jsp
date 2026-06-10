<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Modifier catégorie — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>body { background-color: #f8f9fa; }</style>
</head>
<body>
<%@ include file="../navbar.jsp" %>
<div class="container py-4" style="max-width:500px">
    <div class="d-flex align-items-center mb-4">
        <a href="${pageContext.request.contextPath}/categories/list" class="btn btn-outline-secondary btn-sm me-3">← Retour</a>
        <h2 class="fw-bold mb-0">Modifier la catégorie</h2>
    </div>
    <div class="card border-0 shadow-sm">
        <div class="card-body p-4">
            <c:if test="${not empty erreur}">
                <div class="alert alert-danger">${erreur}</div>
            </c:if>
            <form action="${pageContext.request.contextPath}/categories/edit" method="post" class="row g-3">
                <input type="hidden" name="id" value="${categorie.id}">
                <div class="col-md-3">
                    <label class="form-label fw-semibold">Icône</label>
                    <input type="text" name="icone" class="form-control" value="${categorie.icone}" maxlength="5">
                </div>
                <div class="col-md-9">
                    <label class="form-label fw-semibold">Nom</label>
                    <input type="text" name="nom" class="form-control" value="${categorie.nom}" required>
                </div>
                <div class="col-12">
                    <button type="submit" class="btn btn-primary w-100">Enregistrer</button>
                </div>
            </form>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
