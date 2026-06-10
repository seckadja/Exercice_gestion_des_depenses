<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tableau de bord — DepensesApp</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        body { background-color: #f8f9fa; }
        .card-stat { border-left: 4px solid #0d6efd; }
        .card-stat.success { border-left-color: #198754; }
        .card-stat.warning { border-left-color: #ffc107; }
    </style>
</head>
<body>
<%@ include file="../navbar.jsp" %>

<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold"> Tableau de bord</h2>
        <a href="${pageContext.request.contextPath}/depenses/add" class="btn btn-primary">
            + Ajouter une dépense
        </a>
    </div>

    <!-- Filtres période -->
    <div class="card mb-4 border-0 shadow-sm">
        <div class="card-body">
            <form method="get" class="row g-2 align-items-end">
                <div class="col-auto">
                    <label class="form-label small fw-semibold">Période rapide</label>
                    <div class="btn-group d-block">
                        <a href="?periode=semaine" class="btn btn-sm ${periode=='semaine'?'btn-primary':'btn-outline-secondary'}">Semaine</a>
                        <a href="?periode=mois"    class="btn btn-sm ${periode=='mois'||empty periode?'btn-primary':'btn-outline-secondary'}">Ce mois</a>
                        <a href="?periode=annee"   class="btn btn-sm ${periode=='annee'?'btn-primary':'btn-outline-secondary'}">Cette année</a>
                    </div>
                </div>
                <div class="col-auto">
                    <label class="form-label small fw-semibold">Du</label>
                    <input type="date" name="debut" class="form-control form-control-sm" value="${debut}">
                    <input type="hidden" name="periode" value="custom">
                </div>
                <div class="col-auto">
                    <label class="form-label small fw-semibold">Au</label>
                    <input type="date" name="fin" class="form-control form-control-sm" value="${fin}">
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-sm btn-secondary">Filtrer</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Indicateurs clés -->
    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <div class="card border-0 shadow-sm card-stat h-100">
                <div class="card-body">
                    <p class="text-muted small mb-1">Total sur la période</p>
                    <h3 class="fw-bold text-primary">
                        <fmt:formatNumber value="${totalPeriode}" pattern="#,##0.##"/>
                        ${sessionScope.utilisateur.devise}
                    </h3>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card border-0 shadow-sm card-stat success h-100">
                <div class="card-body">
                    <p class="text-muted small mb-1">Mois précédent</p>
                    <h3 class="fw-bold text-success">
                        <fmt:formatNumber value="${totalMoisPrec}" pattern="#,##0.##"/>
                        ${sessionScope.utilisateur.devise}
                    </h3>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card border-0 shadow-sm card-stat warning h-100">
                <div class="card-body">
                    <p class="text-muted small mb-1">Catégories actives</p>
                    <h3 class="fw-bold text-warning">${parCategorie.size()}</h3>
                </div>
            </div>
        </div>
    </div>

    <!-- Graphiques -->
    <div class="row g-4">
        <!-- Camembert par catégorie -->
        <div class="col-md-5">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-body">
                    <h5 class="card-title fw-bold mb-3"> Répartition par catégorie</h5>
                    <c:choose>
                        <c:when test="${empty parCategorie}">
                            <p class="text-muted text-center py-4">Aucune dépense sur cette période.</p>
                        </c:when>
                        <c:otherwise>
                            <canvas id="chartCategorie" height="250"></canvas>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- Évolution mensuelle -->
        <div class="col-md-7">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-body">
                    <h5 class="card-title fw-bold mb-3"> Évolution mensuelle</h5>
                    <canvas id="chartEvolution" height="220"></canvas>
                </div>
            </div>
        </div>

        <!-- Tableau par catégorie -->
        <div class="col-12">
            <div class="card border-0 shadow-sm">
                <div class="card-body">
                    <h5 class="card-title fw-bold mb-3"> Détail par catégorie</h5>
                    <c:if test="${empty parCategorie}">
                        <p class="text-muted">Aucune dépense sur cette période.</p>
                    </c:if>
                    <c:forEach var="cat" items="${parCategorie}">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span>${cat[1]} ${cat[0]}</span>
                            <span class="fw-bold">
                                <fmt:formatNumber value="${cat[2]}" pattern="#,##0.##"/>
                                ${sessionScope.utilisateur.devise}
                            </span>
                        </div>
                        <div class="progress mb-3" style="height:6px">
                            <div class="progress-bar" style="width:${cat[2]/totalPeriode*100}%"></div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
// Données pour les graphiques
const categorieLabels = [<c:forEach var="cat" items="${parCategorie}">'${cat[1]} ${cat[0]}',</c:forEach>];
const categorieData   = [<c:forEach var="cat" items="${parCategorie}">${cat[2]},</c:forEach>];

const moisLabels = ['Jan','Fév','Mar','Avr','Mai','Jun','Jul','Aoû','Sep','Oct','Nov','Déc'];
const evolutionData = new Array(12).fill(0);
<c:forEach var="ev" items="${evolution}">
    evolutionData[${ev[0]}-1] = ${ev[1]};
</c:forEach>

// Camembert
if (categorieData.length > 0) {
    new Chart(document.getElementById('chartCategorie'), {
        type: 'doughnut',
        data: {
            labels: categorieLabels,
            datasets: [{ data: categorieData,
                backgroundColor: ['#0d6efd','#198754','#ffc107','#dc3545','#6f42c1','#0dcaf0','#fd7e14'] }]
        },
        options: { plugins: { legend: { position: 'bottom' } } }
    });
}

// Courbe évolution
new Chart(document.getElementById('chartEvolution'), {
    type: 'line',
    data: {
        labels: moisLabels,
        datasets: [{
            label: 'Dépenses (${sessionScope.utilisateur.devise})',
            data: evolutionData,
            borderColor: '#0d6efd',
            backgroundColor: 'rgba(13,110,253,0.1)',
            fill: true,
            tension: 0.4
        }]
    },
    options: { scales: { y: { beginAtZero: true } } }
});
</script>
</body>
</html>
