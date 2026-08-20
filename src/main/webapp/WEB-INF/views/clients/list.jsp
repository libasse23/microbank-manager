<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h3>Clients <span class="text-muted fs-6">(<c:out value="${total}"/>)</span></h3>
    <a href="${pageContext.request.contextPath}/clients/create" class="btn btn-primary">+ Nouveau client</a>
</div>

<c:if test="${not empty success}">
    <div class="alert alert-success"><c:out value="${success}"/></div>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/clients" class="row g-2 mb-3">
    <div class="col-auto">
        <input type="text" name="search" class="form-control" placeholder="Nom, prénom, téléphone, pièce..."
               value="${search}">
    </div>
    <div class="col-auto">
        <button type="submit" class="btn btn-outline-primary">Rechercher</button>
    </div>
</form>

<c:if test="${empty clients}">
    <div class="alert alert-info">Aucun client trouvé.</div>
</c:if>

<c:if test="${not empty clients}">
<table class="table table-hover align-middle bg-white shadow-sm">
    <thead class="table-dark">
        <tr>
            <th>N°</th><th>Nom</th><th>Prénom</th><th>Téléphone</th><th>Email</th><th>Statut</th><th>Actions</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach var="client" items="${clients}">
        <tr>
            <td>C<fmt:formatNumber value="${client.id}" pattern="000"/></td>
            <td><c:out value="${client.nom}"/></td>
            <td><c:out value="${client.prenom}"/></td>
            <td><c:out value="${client.telephone}"/></td>
            <td><c:out value="${client.email}"/></td>
            <td>
                <span class="badge ${client.statut == 'ACTIF' ? 'bg-success' : 'bg-secondary'}">
                    <c:out value="${client.statut}"/>
                </span>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/clients/details?id=${client.id}"
                   class="btn btn-sm btn-outline-primary">Voir</a>
                <a href="${pageContext.request.contextPath}/clients/update?id=${client.id}"
                   class="btn btn-sm btn-outline-secondary">Modifier</a>
                <a href="${pageContext.request.contextPath}/clients/delete?id=${client.id}"
                   class="btn btn-sm btn-outline-danger"
                   onclick="return confirm('Supprimer ce client ?');">Supprimer</a>
            </td>
        </tr>
        </c:forEach>
    </tbody>
</table>

<nav>
    <ul class="pagination">
        <li class="page-item ${page == 0 ? 'disabled' : ''}">
            <a class="page-link" href="?search=${search}&page=${page-1}&size=${size}">&laquo; Précédent</a>
        </li>
        <c:forEach begin="0" end="${totalPages-1}" var="p">
            <li class="page-item ${p == page ? 'active' : ''}">
                <a class="page-link" href="?search=${search}&page=${p}&size=${size}"><c:out value="${p+1}"/></a>
            </li>
        </c:forEach>
        <li class="page-item ${page+1 >= totalPages ? 'disabled' : ''}">
            <a class="page-link" href="?search=${search}&page=${page+1}&size=${size}">Suivant &raquo;</a>
        </li>
    </ul>
</nav>
</c:if>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
