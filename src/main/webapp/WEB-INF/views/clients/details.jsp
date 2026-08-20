<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h3>Fiche client : <c:out value="${client.prenom} ${client.nom}"/></h3>
    <a href="${pageContext.request.contextPath}/clients/update?id=${client.id}"
       class="btn btn-outline-secondary">Modifier</a>
</div>

<c:if test="${not empty success}">
    <div class="alert alert-success"><c:out value="${success}"/></div>
</c:if>

<div class="card p-4 shadow-sm mb-4">
    <div class="row">
        <div class="col-md-4"><strong>Téléphone :</strong> <c:out value="${client.telephone}"/></div>
        <div class="col-md-4"><strong>Email :</strong> <c:out value="${client.email}"/></div>
        <div class="col-md-4"><strong>Statut :</strong>
            <span class="badge ${client.statut == 'ACTIF' ? 'bg-success' : 'bg-secondary'}">
                <c:out value="${client.statut}"/>
            </span>
        </div>
        <div class="col-md-4 mt-2"><strong>Naissance :</strong> <c:out value="${client.dateNaissance}"/></div>
        <div class="col-md-4 mt-2"><strong>Pièce :</strong> <c:out value="${client.numeroPiece}"/></div>
        <div class="col-md-4 mt-2"><strong>Client depuis :</strong> <c:out value="${client.dateCreation}"/></div>
        <div class="col-12 mt-2"><strong>Adresse :</strong> <c:out value="${client.adresse}"/></div>
        <c:if test="${not empty client.pieceDocumentPath}">
            <div class="col-12 mt-2">
                <strong>Document d'identité :</strong>
                <a href="${pageContext.request.contextPath}/${client.pieceDocumentPath}" target="_blank">voir le fichier</a>
            </div>
        </c:if>
    </div>
</div>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4>Comptes</h4>
    <a href="${pageContext.request.contextPath}/accounts/create?clientId=${client.id}"
       class="btn btn-primary btn-sm">+ Ouvrir un compte</a>
</div>

<c:if test="${empty comptes}">
    <div class="alert alert-info">Aucun compte pour ce client.</div>
</c:if>

<c:if test="${not empty comptes}">
<table class="table table-hover bg-white shadow-sm">
    <thead class="table-dark">
        <tr><th>N° Compte</th><th>Type</th><th>Solde</th><th>Statut</th><th>Actions</th></tr>
    </thead>
    <tbody>
    <c:forEach var="compte" items="${comptes}">
        <tr>
            <td><c:out value="${compte.numeroCompte}"/></td>
            <td><c:out value="${compte.type}"/></td>
            <td><c:out value="${compte.solde}"/> FCFA</td>
            <td>
                <span class="badge ${compte.statut == 'ACTIF' ? 'bg-success' : 'bg-warning'}">
                    <c:out value="${compte.statut}"/>
                </span>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/accounts/details?id=${compte.id}"
                   class="btn btn-sm btn-outline-primary">Voir</a>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</c:if>

<a href="${pageContext.request.contextPath}/clients" class="btn btn-outline-secondary">&laquo; Retour à la liste</a>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
