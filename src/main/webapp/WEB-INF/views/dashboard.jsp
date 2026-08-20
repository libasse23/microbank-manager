<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-4">Tableau de bord</h3>

<div class="row g-3">
    <div class="col-md-3">
        <div class="card text-center shadow-sm border-0">
            <div class="card-body">
                <div class="text-muted small">Clients</div>
                <div class="fs-2 fw-bold text-primary"><c:out value="${nbClients}"/></div>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card text-center shadow-sm border-0">
            <div class="card-body">
                <div class="text-muted small">Comptes</div>
                <div class="fs-2 fw-bold text-success"><c:out value="${nbComptes}"/></div>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card text-center shadow-sm border-0">
            <div class="card-body">
                <div class="text-muted small">Solde total</div>
                <div class="fs-4 fw-bold text-dark"><fmt:formatNumber value="${soldeTotal}" type="number"/> FCFA</div>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card text-center shadow-sm border-0">
            <div class="card-body">
                <div class="text-muted small">Opérations du jour</div>
                <div class="fs-2 fw-bold text-warning"><c:out value="${operationsDuJour}"/></div>
            </div>
        </div>
    </div>
</div>

<div class="mt-4 d-flex gap-2">
    <a href="${pageContext.request.contextPath}/clients/create" class="btn btn-primary">+ Nouveau client</a>
    <a href="${pageContext.request.contextPath}/clients" class="btn btn-outline-secondary">Liste des clients</a>
    <a href="${pageContext.request.contextPath}/accounts" class="btn btn-outline-secondary">Liste des comptes</a>
</div>

<hr class="my-4">
<h4 class="mb-3">Statistiques complémentaires</h4>

<div class="row g-3">
    <div class="col-md-4">
        <div class="card p-3 shadow-sm border-0">
            <h6 class="text-muted">Comptes par statut</h6>
            <div>Actifs : <span class="badge bg-success"><c:out value="${nbComptesActifs}"/></span></div>
            <div>Bloqués : <span class="badge bg-warning"><c:out value="${nbComptesBloques}"/></span></div>
            <div>Clôturés : <span class="badge bg-secondary"><c:out value="${nbComptesClotures}"/></span></div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card p-3 shadow-sm border-0">
            <h6 class="text-muted">Répartition par type de compte</h6>
            <c:forEach var="row" items="${repartitionType}">
                <div><c:out value="${row[0]}"/> : <span class="badge bg-primary"><c:out value="${row[1]}"/></span></div>
            </c:forEach>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card p-3 shadow-sm border-0">
            <h6 class="text-muted">Top 5 clients (solde total)</h6>
            <c:forEach var="row" items="${topClients}">
                <div><c:out value="${row[1]} ${row[0]}"/> — <fmt:formatNumber value="${row[2]}" type="number"/> FCFA</div>
            </c:forEach>
            <c:if test="${empty topClients}">
                <div class="text-muted small">Aucune donnée pour le moment.</div>
            </c:if>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
