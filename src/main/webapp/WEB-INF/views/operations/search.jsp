<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-3">Recherche avancée des opérations</h3>
<p class="text-muted">Bonus : recherche combinée par client, type, période et montant, tous comptes confondus.</p>

<form method="get" action="${pageContext.request.contextPath}/operations/search" class="row g-2 mb-3 bg-white p-3 shadow-sm rounded">
    <div class="col-md-3">
        <label class="form-label small">Client (nom/prénom)</label>
        <input type="text" name="client" class="form-control" value="${client}" placeholder="Ex : Ndiaye">
    </div>
    <div class="col-md-2">
        <label class="form-label small">Type</label>
        <select name="type" class="form-select">
            <option value="TOUS" ${type == 'TOUS' || empty type ? 'selected' : ''}>Tous</option>
            <option value="DEPOT" ${type == 'DEPOT' ? 'selected' : ''}>Dépôt</option>
            <option value="RETRAIT" ${type == 'RETRAIT' ? 'selected' : ''}>Retrait</option>
            <option value="VIREMENT_DEBIT" ${type == 'VIREMENT_DEBIT' ? 'selected' : ''}>Virement émis</option>
            <option value="VIREMENT_CREDIT" ${type == 'VIREMENT_CREDIT' ? 'selected' : ''}>Virement reçu</option>
        </select>
    </div>
    <div class="col-md-2">
        <label class="form-label small">Du</label>
        <input type="date" name="du" class="form-control" value="${du}">
    </div>
    <div class="col-md-2">
        <label class="form-label small">Au</label>
        <input type="date" name="au" class="form-control" value="${au}">
    </div>
    <div class="col-md-1">
        <label class="form-label small">Min</label>
        <input type="number" name="montantMin" class="form-control" value="${montantMin}">
    </div>
    <div class="col-md-1">
        <label class="form-label small">Max</label>
        <input type="number" name="montantMax" class="form-control" value="${montantMax}">
    </div>
    <div class="col-md-1 d-flex align-items-end">
        <button type="submit" class="btn btn-primary w-100">OK</button>
    </div>
</form>

<c:if test="${empty operations}">
    <div class="alert alert-info">Renseigne au moins un critère pour lancer la recherche.</div>
</c:if>

<c:if test="${not empty operations}">
<table class="table table-hover bg-white shadow-sm">
    <thead class="table-dark">
        <tr><th>Date</th><th>Client</th><th>Compte</th><th>Référence</th><th>Type</th><th>Montant</th></tr>
    </thead>
    <tbody>
    <c:forEach var="op" items="${operations}">
        <tr>
            <td><c:out value="${op.dateOperation}"/></td>
            <td><c:out value="${op.account.client.nomComplet}"/></td>
            <td><a href="${pageContext.request.contextPath}/accounts/details?id=${op.account.id}"><c:out value="${op.account.numeroCompte}"/></a></td>
            <td><c:out value="${op.reference}"/></td>
            <td><c:out value="${op.type}"/></td>
            <td><c:out value="${op.montant}"/> FCFA</td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<nav>
    <ul class="pagination">
        <li class="page-item ${page == 0 ? 'disabled' : ''}">
            <a class="page-link" href="?client=${client}&type=${type}&du=${du}&au=${au}&montantMin=${montantMin}&montantMax=${montantMax}&page=${page-1}&size=${size}">&laquo; Précédent</a>
        </li>
        <c:forEach begin="0" end="${totalPages-1}" var="p">
            <li class="page-item ${p == page ? 'active' : ''}">
                <a class="page-link" href="?client=${client}&type=${type}&du=${du}&au=${au}&montantMin=${montantMin}&montantMax=${montantMax}&page=${p}&size=${size}"><c:out value="${p+1}"/></a>
            </li>
        </c:forEach>
        <li class="page-item ${page+1 >= totalPages ? 'disabled' : ''}">
            <a class="page-link" href="?client=${client}&type=${type}&du=${du}&au=${au}&montantMin=${montantMin}&montantMax=${montantMax}&page=${page+1}&size=${size}">Suivant &raquo;</a>
        </li>
    </ul>
</nav>
</c:if>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
