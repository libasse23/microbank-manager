<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h3>Compte <c:out value="${account.numeroCompte}"/></h3>
    <div class="no-print">
        <a href="${pageContext.request.contextPath}/operations/deposit?accountId=${account.id}"
           class="btn btn-success btn-sm">Dépôt</a>
        <a href="${pageContext.request.contextPath}/operations/withdraw?accountId=${account.id}"
           class="btn btn-warning btn-sm">Retrait</a>
        <a href="${pageContext.request.contextPath}/operations/transfer?accountId=${account.id}"
           class="btn btn-info btn-sm">Virement</a>
        <a href="${pageContext.request.contextPath}/operations/statement-pdf?accountId=${account.id}"
           class="btn btn-outline-dark btn-sm">Relevé PDF</a>
        <button type="button" onclick="window.print()" class="btn btn-outline-secondary btn-sm">Imprimer</button>
    </div>
</div>

<c:if test="${not empty success}">
    <div class="alert alert-success no-print"><c:out value="${success}"/></div>
</c:if>

<div class="card p-4 shadow-sm mb-4">
    <div class="row">
        <div class="col-md-3"><strong>Titulaire :</strong> <c:out value="${account.client.nomComplet}"/></div>
        <div class="col-md-3"><strong>Type :</strong> <c:out value="${account.type}"/></div>
        <div class="col-md-3"><strong>Solde :</strong> <c:out value="${account.solde}"/> FCFA</div>
        <div class="col-md-3"><strong>Statut :</strong>
            <span class="badge ${account.statut == 'ACTIF' ? 'bg-success' : 'bg-warning'}">
                <c:out value="${account.statut}"/>
            </span>
        </div>
        <div class="col-md-3 mt-2"><strong>Ouvert le :</strong> <c:out value="${account.dateOuverture}"/></div>
        <c:if test="${not empty account.agence}">
            <div class="col-md-3 mt-2"><strong>Agence :</strong> <c:out value="${account.agence.nom}"/></div>
        </c:if>
    </div>
</div>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4>Dernières opérations</h4>
    <a href="${pageContext.request.contextPath}/operations?accountId=${account.id}"
       class="btn btn-outline-primary btn-sm">Voir l'historique complet</a>
</div>

<c:if test="${empty operations}">
    <div class="alert alert-info">Aucune opération pour ce compte.</div>
</c:if>

<c:if test="${not empty operations}">
<table class="table table-sm bg-white shadow-sm">
    <thead class="table-dark">
        <tr><th>Date</th><th>Référence</th><th>Type</th><th>Montant</th></tr>
    </thead>
    <tbody>
    <c:forEach var="op" items="${operations}">
        <tr>
            <td><c:out value="${op.dateOperation}"/></td>
            <td><c:out value="${op.reference}"/></td>
            <td><c:out value="${op.type}"/></td>
            <td><c:out value="${op.montant}"/> FCFA</td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</c:if>

<a href="${pageContext.request.contextPath}/clients/details?id=${account.client.id}"
   class="btn btn-outline-secondary">&laquo; Retour au client</a>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
