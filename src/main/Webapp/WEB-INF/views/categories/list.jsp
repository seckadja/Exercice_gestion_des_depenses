<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Catégories — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>body { background-color: #f8f9fa; }</style>
</head>
<body>
<%@ include file="../navbar.jsp" %>

<div class="container py-4" style="max-width:700px">
    <h2 class="fw-bold mb-4"> Mes catégories</h2>

    <!-- Alertes -->
    <c:if test="${param.success eq 'added'}">
        <div class="alert alert-success alert-dismissible fade show"> Catégorie ajoutée. <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>
    <c:if test="${param.success eq 'updated'}">
        <div class="alert alert-success alert-dismissible fade show"> Catégorie mise à jour. <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>
    <c:if test="${param.success eq 'deleted'}">
        <div class="alert alert-warning alert-dismissible fade show"> Catégorie supprimée. <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>
    <c:if test="${param.erreur eq 'utilisee'}">
        <div class="alert alert-danger alert-dismissible fade show"> Impossible de supprimer : cette catégorie est utilisée par des dépenses. <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-danger">${erreur}</div>
    </c:if>

    <!-- Formulaire ajout -->
    <div class="card border-0 shadow-sm mb-4">
        <div class="card-body">
            <h5 class="fw-bold mb-3"> Nouvelle catégorie</h5>
            <form action="${pageContext.request.contextPath}/categories/add" method="post" class="row g-2">
                <div class="col-md-2">
                    <input type="text" name="icone" class="form-control" placeholder="" maxlength="5">
                </div>
                <div class="col-md-7">
                    <input type="text" name="nom" class="form-control" placeholder="Nom de la catégorie" required>
                </div>
                <div class="col-md-3">
                    <button type="submit" class="btn btn-primary w-100">Ajouter</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Liste des catégories -->
    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <c:choose>
                <c:when test="${empty categories}">
                    <p class="text-muted text-center py-4">Aucune catégorie.</p>
                </c:when>
                <c:otherwise>
                    <ul class="list-group list-group-flush">
                        <c:forEach var="cat" items="${categories}">
                            <li class="list-group-item d-flex justify-content-between align-items-center">
                                <span class="fs-5">${cat.icone} <strong>${cat.nom}</strong></span>
                                <div>
                                    <a href="${pageContext.request.contextPath}/categories/edit?id=${cat.id}"
                                       class="btn btn-sm btn-outline-primary me-1"> Modifier</a>
                                    <a href="${pageContext.request.contextPath}/categories/delete?id=${cat.id}"
                                       class="btn btn-sm btn-outline-danger"
                                       onclick="return confirm('Supprimer la catégorie ${cat.nom} ?')">supprimer</a>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
