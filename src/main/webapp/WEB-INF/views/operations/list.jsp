<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h3>Historique - Compte <c:out value="${account.numeroCompte}"/></h3>
    <div class="no-print">
        <a href="${pageContext.request.contextPath}/operations/statement-pdf?accountId=${account.id}&du=${du}&au=${au}"
           class="btn btn-outline-dark btn-sm">Relevé PDF (période filtrée)</a>
        <a href="${pageContext.request.contextPath}/operations/export-csv?accountId=${account.id}&type=${type}&du=${du}&au=${au}&montantMin=${montantMin}&montantMax=${montantMax}"
           class="btn btn-outline-dark btn-sm">Exporter CSV</a>
        <button type="button" onclick="window.print()" class="btn btn-outline-secondary btn-sm">Imprimer</button>
    </div>
</div>

<form method="get" action="${pageContext.request.contextPath}/operations" class="row g-2 mb-3 bg-white p-3 shadow-sm rounded">
    <input type="hidden" name="accountId" value="${account.id}">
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
    <div class="col-md-2">
        <label class="form-label small">Montant min</label>
        <input type="number" name="montantMin" class="form-control" value="${montantMin}">
    </div>
    <div class="col-md-2">
        <label class="form-label small">Montant max</label>
        <input type="number" name="montantMax" class="form-control" value="${montantMax}">
    </div>
    <div class="col-md-2 d-flex align-items-end">
        <button type="submit" class="btn btn-primary w-100">Rechercher</button>
    </div>
</form>

<c:if test="${empty operations}">
    <div class="alert alert-info">Aucune opération trouvée pour ces critères.</div>
</c:if>

<c:if test="${not empty operations}">
<table class="table table-hover bg-white shadow-sm">
    <thead class="table-dark">
        <tr><th>Date</th><th>Référence</th><th>Type</th><th>Montant</th><th>Description</th></tr>
    </thead>
    <tbody>
    <c:forEach var="op" items="${operations}">
        <tr>
            <td><c:out value="${op.dateOperation}"/></td>
            <td><c:out value="${op.reference}"/></td>
            <td>
                <c:choose>
                    <c:when test="${op.type == 'DEPOT' || op.type == 'VIREMENT_CREDIT'}">
                        <span class="badge bg-success"><c:out value="${op.type}"/></span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge bg-danger"><c:out value="${op.type}"/></span>
                    </c:otherwise>
                </c:choose>
            </td>
            <td><c:out value="${op.montant}"/> FCFA</td>
            <td><c:out value="${op.description}"/></td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<nav>
    <ul class="pagination">
        <li class="page-item ${page == 0 ? 'disabled' : ''}">
            <a class="page-link" href="?accountId=${account.id}&type=${type}&du=${du}&au=${au}&montantMin=${montantMin}&montantMax=${montantMax}&page=${page-1}&size=${size}">&laquo; Précédent</a>
        </li>
        <c:forEach begin="0" end="${totalPages-1}" var="p">
            <li class="page-item ${p == page ? 'active' : ''}">
                <a class="page-link" href="?accountId=${account.id}&type=${type}&du=${du}&au=${au}&montantMin=${montantMin}&montantMax=${montantMax}&page=${p}&size=${size}"><c:out value="${p+1}"/></a>
            </li>
        </c:forEach>
        <li class="page-item ${page+1 >= totalPages ? 'disabled' : ''}">
            <a class="page-link" href="?accountId=${account.id}&type=${type}&du=${du}&au=${au}&montantMin=${montantMin}&montantMax=${montantMax}&page=${page+1}&size=${size}">Suivant &raquo;</a>
        </li>
    </ul>
</nav>
</c:if>

<a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}"
   class="btn btn-outline-secondary">&laquo; Retour au compte</a>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
