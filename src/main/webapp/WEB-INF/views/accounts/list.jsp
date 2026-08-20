<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-3">Comptes <span class="text-muted fs-6">(<c:out value="${total}"/>)</span></h3>

<form method="get" action="${pageContext.request.contextPath}/accounts" class="row g-2 mb-3">
    <div class="col-auto">
        <input type="text" name="search" class="form-control" placeholder="N° compte, nom client..."
               value="${search}">
    </div>
    <div class="col-auto">
        <button type="submit" class="btn btn-outline-primary">Rechercher</button>
    </div>
</form>

<c:if test="${empty accounts}">
    <div class="alert alert-info">Aucun compte trouvé.</div>
</c:if>

<c:if test="${not empty accounts}">
<table class="table table-hover bg-white shadow-sm">
    <thead class="table-dark">
        <tr><th>N° Compte</th><th>Titulaire</th><th>Type</th><th>Solde</th><th>Statut</th><th>Actions</th></tr>
    </thead>
    <tbody>
    <c:forEach var="account" items="${accounts}">
        <tr>
            <td><c:out value="${account.numeroCompte}"/></td>
            <td><c:out value="${account.client.nomComplet}"/></td>
            <td><c:out value="${account.type}"/></td>
            <td><c:out value="${account.solde}"/> FCFA</td>
            <td>
                <span class="badge ${account.statut == 'ACTIF' ? 'bg-success' : 'bg-warning'}">
                    <c:out value="${account.statut}"/>
                </span>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}"
                   class="btn btn-sm btn-outline-primary">Voir</a>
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
