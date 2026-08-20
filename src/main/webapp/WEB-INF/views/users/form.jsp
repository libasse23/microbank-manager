<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-4">Nouvel utilisateur</h3>

<c:if test="${not empty error}">
    <div class="alert alert-danger"><c:out value="${error}"/></div>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/users/create" class="card p-4 shadow-sm">
    <div class="row g-3">
        <div class="col-md-6">
            <label class="form-label">Nom *</label>
            <input type="text" name="nom" class="form-control" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Prénom *</label>
            <input type="text" name="prenom" class="form-control" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Identifiant (login) *</label>
            <input type="text" name="login" class="form-control" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Mot de passe *</label>
            <input type="password" name="password" class="form-control" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Rôle *</label>
            <select name="role" class="form-select" required>
                <option value="AGENT">Agent</option>
                <option value="ADMIN">Administrateur</option>
            </select>
        </div>
    </div>
    <div class="mt-4">
        <button type="submit" class="btn btn-primary">Créer</button>
        <a href="${pageContext.request.contextPath}/users" class="btn btn-outline-secondary">Annuler</a>
    </div>
</form>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
