<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h3 class="mb-4"><c:choose>
    <c:when test="${not empty client.id}">Modifier le client</c:when>
    <c:otherwise>Nouveau client</c:otherwise>
</c:choose></h3>

<c:if test="${not empty error}">
    <div class="alert alert-danger"><c:out value="${error}"/></div>
</c:if>

<form method="post"
      action="${pageContext.request.contextPath}/clients/${not empty client.id ? 'update' : 'create'}"
      enctype="multipart/form-data"
      class="card p-4 shadow-sm">

    <c:if test="${not empty client.id}">
        <input type="hidden" name="id" value="${client.id}">
    </c:if>

    <div class="row g-3">
        <div class="col-md-6">
            <label class="form-label">Nom *</label>
            <input type="text" name="nom" class="form-control" value="${client.nom}" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Prénom *</label>
            <input type="text" name="prenom" class="form-control" value="${client.prenom}" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Date de naissance</label>
            <input type="date" name="dateNaissance" class="form-control" value="${client.dateNaissance}">
        </div>
        <div class="col-md-6">
            <label class="form-label">Téléphone *</label>
            <input type="text" name="telephone" class="form-control" value="${client.telephone}" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Email</label>
            <input type="email" name="email" class="form-control" value="${client.email}">
        </div>
        <div class="col-md-6">
            <label class="form-label">Numéro de pièce</label>
            <input type="text" name="numeroPiece" class="form-control" value="${client.numeroPiece}">
        </div>
        <div class="col-12">
            <label class="form-label">Adresse</label>
            <textarea name="adresse" class="form-control" rows="2">${client.adresse}</textarea>
        </div>
        <div class="col-12">
            <label class="form-label">Pièce d'identité (scan/photo)</label>
            <input type="file" name="pieceDocument" class="form-control" accept=".pdf,.jpg,.jpeg,.png">
            <c:if test="${not empty client.pieceDocumentPath}">
                <div class="form-text">
                    Document actuel :
                    <a href="${pageContext.request.contextPath}/${client.pieceDocumentPath}" target="_blank">voir le fichier</a>
                    (laisser vide pour conserver)
                </div>
            </c:if>
        </div>
    </div>

    <div class="mt-4">
        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a href="${pageContext.request.contextPath}/clients" class="btn btn-outline-secondary">Annuler</a>
    </div>
</form>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
