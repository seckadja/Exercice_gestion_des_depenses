<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mes dépenses — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>body { background-color: #f8f9fa; }</style>
</head>
<body>
<%@ include file="../navbar.jsp" %>

<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2 class="fw-bold">💸 Mes dépenses</h2>
        <a href="${pageContext.request.contextPath}/depenses/add" class="btn btn-primary">+ Ajouter</a>
    </div>

    <!-- Alertes -->
    <c:if test="${param.success eq 'added'}">
        <div class="alert alert-success alert-dismissible fade show">Dépense ajoutée avec succès. <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>
    <c:if test="${param.success eq 'updated'}">
        <div class="alert alert-success alert-dismissible fade show">Dépense mise à jour. <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>
    <c:if test="${param.success eq 'deleted'}">
        <div class="alert alert-warning alert-dismissible fade show">Dépense supprimée. <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>

    <!-- Filtres -->
    <div class="card border-0 shadow-sm mb-4">
        <div class="card-body">
            <form method="get" class="row g-2">
                <div class="col-md-3">
                    <label class="form-label small">Période rapide</label>
                    <div class="btn-group w-100">
                        <a href="?periode=aujourd_hui" class="btn btn-sm btn-outline-secondary">Auj.</a>
                        <a href="?periode=semaine"     class="btn btn-sm btn-outline-secondary">Semaine</a>
                        <a href="?periode=mois"        class="btn btn-sm btn-outline-secondary">Mois</a>
                    </div>
                </div>
                <div class="col-md-2">
                    <label class="form-label small">Du</label>
                    <input type="date" name="dateDebut" class="form-control form-control-sm" value="${param.dateDebut}">
                </div>
                <div class="col-md-2">
                    <label class="form-label small">Au</label>
                    <input type="date" name="dateFin" class="form-control form-control-sm" value="${param.dateFin}">
                </div>
                <div class="col-md-2">
                    <label class="form-label small">Catégorie</label>
                    <select name="categorieId" class="form-select form-select-sm">
                        <option value="">Toutes</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}" ${param.categorieId eq cat.id?'selected':''}>${cat.icone} ${cat.nom}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label small">Recherche</label>
                    <input type="text" name="motCle" class="form-control form-control-sm"
                           placeholder="Description..." value="${param.motCle}">
                </div>
                <div class="col-md-1 d-flex align-items-end">
                    <button type="submit" class="btn btn-sm btn-primary w-100">🔍</button>
                </div>
                <div class="col-md-2">
                    <label class="form-label small">Montant min</label>
                    <input type="number" name="montantMin" class="form-control form-control-sm"
                           placeholder="0" value="${param.montantMin}" step="0.01">
                </div>
                <div class="col-md-2">
                    <label class="form-label small">Montant max</label>
                    <input type="number" name="montantMax" class="form-control form-control-sm"
                           placeholder="9999" value="${param.montantMax}" step="0.01">
                </div>
                <div class="col-md-2">
                    <label class="form-label small">Tri</label>
                    <select name="tri" class="form-select form-select-sm">
                        <option value="date_desc"     ${param.tri eq 'date_desc'?'selected':''}>Date (récent)</option>
                        <option value="date_asc"      ${param.tri eq 'date_asc'?'selected':''}>Date (ancien)</option>
                        <option value="montant_desc"  ${param.tri eq 'montant_desc'?'selected':''}>Montant (↓)</option>
                        <option value="montant_asc"   ${param.tri eq 'montant_asc'?'selected':''}>Montant (↑)</option>
                    </select>
                </div>
                <div class="col-md-2 d-flex align-items-end">
                    <a href="${pageContext.request.contextPath}/depenses/list" class="btn btn-sm btn-outline-secondary w-100">Réinitialiser</a>
                </div>
            </form>
        </div>
    </div>

    <!-- Tableau -->
    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <div class="d-flex justify-content-between align-items-center px-3 pt-3 pb-2">
                <small class="text-muted">${total} dépense(s) trouvée(s)</small>
            </div>
            <c:choose>
                <c:when test="${empty depenses}">
                    <div class="text-center py-5 text-muted">
                        <h4> Aucune dépense trouvée</h4>
                        <a href="${pageContext.request.contextPath}/depenses/add" class="btn btn-primary mt-2">Ajouter une dépense</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>Date</th>
                                    <th>Description</th>
                                    <th>Catégorie</th>
                                    <th>Moyen</th>
                                    <th class="text-end">Montant</th>
                                    <th class="text-center">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="d" items="${depenses}">
                                    <tr>
                                        <td><small class="text-muted">${d.date}</small></td>
                                        <td>${d.description}</td>
                                        <td><span class="badge bg-light text-dark">${d.categorie.icone} ${d.categorie.nom}</span></td>
                                        <td><small>${d.moyenPaiement}</small></td>
                                        <td class="text-end fw-bold text-primary">
                                            <fmt:formatNumber value="${d.montant}" pattern="#,##0.##"/>
                                            ${sessionScope.utilisateur.devise}
                                        </td>
                                        <td class="text-center">
                                            <a href="${pageContext.request.contextPath}/depenses/edit?id=${d.id}"
                                               class="btn btn-sm btn-outline-primary">modifier cette dépense</a>
                                            <a href="${pageContext.request.contextPath}/depenses/delete?id=${d.id}"
                                               class="btn btn-sm btn-outline-danger"
                                               onclick="return confirm('Supprimer cette dépense ?')">Supprimer</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <!-- Pagination -->
                    <c:if test="${totalPages > 1}">
                        <div class="d-flex justify-content-center py-3">
                            <nav>
                                <ul class="pagination pagination-sm mb-0">
                                    <c:forEach begin="1" end="${totalPages}" var="p">
                                        <li class="page-item ${p eq page?'active':''}">
                                            <a class="page-link" href="?page=${p}&tri=${param.tri}&motCle=${param.motCle}&categorieId=${param.categorieId}&dateDebut=${param.dateDebut}&dateFin=${param.dateFin}">${p}</a>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </nav>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
