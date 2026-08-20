<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-4">Virement</h3>

<c:if test="${not empty error}">
    <div class="alert alert-danger"><c:out value="${error}"/></div>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/operations/transfer" class="card p-4 shadow-sm">
    <input type="hidden" name="sourceId" value="${account.id}">
    <div class="mb-3">
        <label class="form-label">Compte source</label>
        <input type="text" class="form-control" value="${account.numeroCompte} - ${account.client.nomComplet}" disabled>
    </div>
    <div class="mb-3">
        <label class="form-label">Solde disponible</label>
        <input type="text" class="form-control" value="${account.solde} FCFA" disabled>
    </div>
    <div class="mb-3">
        <label class="form-label">N° compte destinataire *</label>
        <input type="text" name="destNumero" class="form-control" required placeholder="Ex : CPT100002">
    </div>
    <div class="mb-3">
        <label class="form-label">Montant (FCFA) *</label>
        <input type="number" step="0.01" min="0.01" name="montant" class="form-control" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Description</label>
        <input type="text" name="description" class="form-control" placeholder="Optionnel">
    </div>
    <button type="submit" class="btn btn-info text-white">Valider le virement</button>
    <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}"
       class="btn btn-outline-secondary">Annuler</a>
</form>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
