<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h3>Agences</h3>
    <a href="${pageContext.request.contextPath}/agences/create" class="btn btn-primary">+ Nouvelle agence</a>
</div>

<c:if test="${empty agences}">
    <div class="alert alert-info">Aucune agence enregistrée.</div>
</c:if>

<c:if test="${not empty agences}">
<table class="table table-hover bg-white shadow-sm">
    <thead class="table-dark">
        <tr><th>Nom</th><th>Adresse</th><th>Téléphone</th><th>Nombre de comptes</th></tr>
    </thead>
    <tbody>
    <c:forEach var="ag" items="${agences}">
        <tr>
            <td><c:out value="${ag.nom}"/></td>
            <td><c:out value="${ag.adresse}"/></td>
            <td><c:out value="${ag.telephone}"/></td>
            <td><c:out value="${comptesParAgence[ag.id]}"/></td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</c:if>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
