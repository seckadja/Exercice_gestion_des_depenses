<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Ajouter une dépense — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>body { background-color: #f8f9fa; }</style>
</head>
<body>
<%@ include file="../navbar.jsp" %>

<div class="container py-4" style="max-width:600px">
    <div class="d-flex align-items-center mb-4">
        <a href="${pageContext.request.contextPath}/depenses/list" class="btn btn-outline-secondary btn-sm me-3">← Retour</a>
        <h2 class="fw-bold mb-0">➕ Nouvelle dépense</h2>
    </div>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-4">
            <c:if test="${not empty erreur}">
                <div class="alert alert-danger">${erreur}</div>
            </c:if>

            <form action="${pageContext.request.contextPath}/depenses/add" method="post">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label fw-semibold">Montant <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <input type="number" name="montant" class="form-control" step="0.01" min="0.01"
                                   placeholder="0.00" required>
                            <span class="input-group-text">${sessionScope.utilisateur.devise}</span>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold">Date <span class="text-danger">*</span></label>
                        <input type="date" name="date" class="form-control" value="${today}" required>
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-semibold">Description <span class="text-danger">*</span></label>
                        <input type="text" name="description" class="form-control"
                               placeholder="Ex: Courses au marché" required minlength="1">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold">Catégorie <span class="text-danger">*</span></label>
                        <select name="categorieId" class="form-select" required>
                            <option value="">-- Choisir --</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.id}">${cat.icone} ${cat.nom}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold">Moyen de paiement</label>
                        <select name="moyenPaiement" class="form-select">
                            <option value="">-- Optionnel --</option>
                            <option value="Espèces"> Espèces</option>
                            <option value="Carte bancaire">Carte bancaire</option>
                            <option value="Mobile Money"> Mobile Money</option>
                            <option value="Virement"> Virement</option>
                        </select>
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-semibold">Lieu (optionnel)</label>
                        <input type="text" name="lieu" class="form-control" placeholder="Ex: Dakar Marché">
                    </div>
                    <div class="col-12 pt-2">
                        <button type="submit" class="btn btn-primary btn-lg w-100">
                             Enregistrer la dépense
                        </button>
                    </div>
                </div>
            </form>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
