<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h3>Utilisateurs</h3>
    <a href="${pageContext.request.contextPath}/users/create" class="btn btn-primary">+ Nouvel utilisateur</a>
</div>

<table class="table table-hover bg-white shadow-sm">
    <thead class="table-dark">
        <tr><th>Nom</th><th>Login</th><th>Rôle</th><th>Statut</th><th>Actions</th></tr>
    </thead>
    <tbody>
    <c:forEach var="u" items="${users}">
        <tr>
            <td><c:out value="${u.prenom} ${u.nom}"/></td>
            <td><c:out value="${u.login}"/></td>
            <td><span class="badge bg-secondary"><c:out value="${u.role}"/></span></td>
            <td>
                <span class="badge ${u.statut == 'ACTIF' ? 'bg-success' : 'bg-danger'}">
                    <c:out value="${u.statut}"/>
                </span>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/users/toggle?id=${u.id}"
                   class="btn btn-sm btn-outline-secondary"
                   onclick="return confirm('Changer le statut de cet utilisateur ?');">
                    ${u.statut == 'ACTIF' ? 'Désactiver' : 'Activer'}
                </a>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
