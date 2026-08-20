<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-4">Ouvrir un compte</h3>

<c:if test="${not empty error}">
    <div class="alert alert-danger"><c:out value="${error}"/></div>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/accounts/create" class="card p-4 shadow-sm">
    <div class="mb-3">
        <label class="form-label">Client</label>
        <input type="text" class="form-control" value="${client.prenom} ${client.nom}" disabled>
        <input type="hidden" name="clientId" value="${client.id}">
    </div>

    <div class="mb-3">
        <label class="form-label">Type de compte</label>
        <div class="form-check">
            <input class="form-check-input" type="radio" name="type" id="courant" value="COURANT" checked>
            <label class="form-check-label" for="courant">Compte courant</label>
        </div>
        <div class="form-check">
            <input class="form-check-input" type="radio" name="type" id="epargne" value="EPARGNE">
            <label class="form-check-label" for="epargne">Compte épargne</label>
        </div>
    </div>

    <div class="mb-3">
        <label class="form-label">Dépôt initial (FCFA)</label>
        <input type="number" step="0.01" min="0" name="depotInitial" class="form-control" value="0" required>
    </div>

    <div class="mb-3">
        <label class="form-label">Agence (optionnel)</label>
        <select name="agenceId" class="form-select">
            <option value="">-- Aucune --</option>
            <c:forEach var="ag" items="${agences}">
                <option value="${ag.id}"><c:out value="${ag.nom}"/></option>
            </c:forEach>
        </select>
    </div>

    <button type="submit" class="btn btn-primary">Créer le compte</button>
    <a href="${pageContext.request.contextPath}/clients/details?id=${client.id}"
       class="btn btn-outline-secondary">Annuler</a>
</form>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
