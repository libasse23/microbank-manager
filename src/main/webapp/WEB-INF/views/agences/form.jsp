<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-4">Nouvelle agence</h3>

<c:if test="${not empty error}">
    <div class="alert alert-danger"><c:out value="${error}"/></div>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/agences/create" class="card p-4 shadow-sm">
    <div class="mb-3">
        <label class="form-label">Nom de l'agence *</label>
        <input type="text" name="nom" class="form-control" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Adresse</label>
        <input type="text" name="adresse" class="form-control">
    </div>
    <div class="mb-3">
        <label class="form-label">Téléphone</label>
        <input type="text" name="telephone" class="form-control">
    </div>
    <button type="submit" class="btn btn-primary">Créer</button>
    <a href="${pageContext.request.contextPath}/agences" class="btn btn-outline-secondary">Annuler</a>
</form>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
